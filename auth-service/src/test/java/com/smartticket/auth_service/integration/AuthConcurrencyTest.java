package com.smartticket.auth_service.integration;

import com.smartticket.auth_service.dto.request.RegisterRequest;
import com.smartticket.auth_service.entity.User;
import com.smartticket.auth_service.enums.Role;
import com.smartticket.auth_service.exception.EmailAlreadyExistsException;
import com.smartticket.auth_service.repository.UserRepository;
import com.smartticket.auth_service.security.CustomUserDetailsService;
import com.smartticket.auth_service.security.JwtService;
import com.smartticket.auth_service.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "dev"})
@Testcontainers(disabledWithoutDocker = true)
class AuthConcurrencyTest extends MySqlIntegrationTestBase {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generatesAndValidatesJwtTokensConcurrently() throws Exception {

        int workerCount = 12;
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        CountDownLatch ready = new CountDownLatch(workerCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int index = 0; index < workerCount; index++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    assertTrue(start.await(10, java.util.concurrent.TimeUnit.SECONDS));

                    var details = org.springframework.security.core.userdetails.User
                            .withUsername("parallel@example.com")
                            .password("encoded")
                            .roles("CUSTOMER")
                            .build();
                    String token = jwtService.generateToken(details);

                    assertTrue(jwtService.isTokenValid(
                            jwtService.parseToken(token),
                            details
                    ));
                    return token;
                }));
            }

            assertTrue(ready.await(
                    10,
                    java.util.concurrent.TimeUnit.SECONDS
            ));
            start.countDown();

            Set<String> tokens = new HashSet<>();
            for (Future<String> future : futures) {
                tokens.add(future.get());
            }
            assertEquals(workerCount, tokens.size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void isolatesCustomerAndAdminSecurityContextsAcrossConcurrentRequests()
            throws Exception {

        String suffix = UUID.randomUUID().toString();
        String customerEmail = "customer-" + suffix + "@example.com";
        String adminEmail = "admin-" + suffix + "@example.com";

        saveUser(customerEmail, Role.CUSTOMER);
        saveUser(adminEmail, Role.ADMIN);

        String customerToken = jwtService.generateToken(
                userDetailsService.loadUserByUsername(customerEmail)
        );
        String adminToken = jwtService.generateToken(
                userDetailsService.loadUserByUsername(adminEmail)
        );

        int workerCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        CountDownLatch ready = new CountDownLatch(workerCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<List<Integer>>> futures = new ArrayList<>();

        try {
            for (int index = 0; index < workerCount; index++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    assertTrue(start.await(
                            10,
                            java.util.concurrent.TimeUnit.SECONDS
                    ));

                    return List.of(
                            status("/api/customer/test", customerToken),
                            status("/api/admin/test", adminToken),
                            status("/api/admin/test", customerToken),
                            status("/api/customer/test", adminToken)
                    );
                }));
            }

            assertTrue(ready.await(
                    10,
                    java.util.concurrent.TimeUnit.SECONDS
            ));
            start.countDown();

            for (Future<List<Integer>> future : futures) {
                assertEquals(List.of(200, 200, 403, 403), future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void allowsOnlyOneConcurrentRegistrationForSameEmail()
            throws Exception {

        String email = "race-" + UUID.randomUUID() + "@example.com";
        int workerCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        CountDownLatch ready = new CountDownLatch(workerCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int index = 0; index < workerCount; index++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    assertTrue(start.await(
                            10,
                            java.util.concurrent.TimeUnit.SECONDS
                    ));

                    try {
                        authService.register(new RegisterRequest(
                                "Concurrent Customer",
                                email,
                                "Str0ng!Password"
                        ));
                        return "created";
                    } catch (EmailAlreadyExistsException exception) {
                        return "duplicate";
                    }
                }));
            }

            assertTrue(ready.await(
                    10,
                    java.util.concurrent.TimeUnit.SECONDS
            ));
            start.countDown();

            List<String> outcomes = new ArrayList<>();
            for (Future<String> future : futures) {
                outcomes.add(future.get());
            }

            assertEquals(1, outcomes.stream()
                    .filter("created"::equals)
                    .count());
            assertEquals(1, outcomes.stream()
                    .filter("duplicate"::equals)
                    .count());
            assertEquals(1, userRepository.findAll().stream()
                    .filter(user -> email.equals(user.getEmail()))
                    .count());
        } finally {
            executor.shutdownNow();
        }
    }

    private void saveUser(String email, Role role) {

        User user = new User();
        user.setName(role.name());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("test-password"));
        user.setRole(role);
        userRepository.saveAndFlush(user);
    }

    private int status(String path, String token) throws Exception {

        return mockMvc.perform(get(path)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        ))
                .andReturn()
                .getResponse()
                .getStatus();
    }
}
