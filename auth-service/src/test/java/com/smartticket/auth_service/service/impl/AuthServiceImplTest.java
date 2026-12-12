package com.smartticket.auth_service.service.impl;

import com.smartticket.auth_service.dto.request.LoginRequest;
import com.smartticket.auth_service.dto.request.RegisterRequest;
import com.smartticket.auth_service.dto.response.AuthResponse;
import com.smartticket.auth_service.dto.response.UserResponse;
import com.smartticket.auth_service.entity.User;
import com.smartticket.auth_service.enums.Role;
import com.smartticket.auth_service.exception.EmailAlreadyExistsException;
import com.smartticket.auth_service.repository.UserRepository;
import com.smartticket.auth_service.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final String PASSWORD = "Str0ng!Password";

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private final PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder(4);

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {

        authService = new AuthServiceImpl(
                userRepository,
                passwordEncoder,
                authenticationManager,
                jwtService
        );
    }

    @Test
    void registersNewUserWithBcryptAndCustomerRole() {

        RegisterRequest request = new RegisterRequest(
                "  New Customer  ",
                "Customer@Example.com",
                PASSWORD
        );
        when(userRepository.existsByEmail("customer@example.com"))
                .thenReturn(false);
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("New Customer", response.name());
        assertEquals("customer@example.com", response.email());
        assertEquals("CUSTOMER", response.role());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertEquals("customer@example.com", savedUser.getEmail());
        assertNotEquals(PASSWORD, savedUser.getPassword());
        assertTrue(passwordEncoder.matches(
                PASSWORD,
                savedUser.getPassword()
        ));
    }

    @Test
    void rejectsDuplicateRegistrationBeforeSaving() {

        when(userRepository.existsByEmail("customer@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(new RegisterRequest(
                        "Customer",
                        "customer@example.com",
                        PASSWORD
                ))
        );

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void logsInWithValidCredentialsAndReturnsTokenDetails() {

        UserDetails principal =
                org.springframework.security.core.userdetails.User
                        .withUsername("customer@example.com")
                        .password("encoded-password")
                        .roles("CUSTOMER")
                        .build();
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user(
                        "customer@example.com",
                        Role.CUSTOMER
                )));
        when(jwtService.generateToken(principal)).thenReturn("jwt-token");
        when(jwtService.getExpiration()).thenReturn(900_000L);

        AuthResponse response = authService.login(new LoginRequest(
                "Customer@Example.com",
                PASSWORD
        ));

        assertEquals("jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertEquals("customer@example.com", response.email());
        assertEquals("CUSTOMER", response.role());
        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));
    }

    @Test
    void propagatesIncorrectCredentials() {

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(new LoginRequest(
                        "customer@example.com",
                        "wrong-password"
                ))
        );

        verify(userRepository, never()).findByEmail(any(String.class));
    }

    @Test
    void retrievesCurrentUserUsingNormalizedEmail() {

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user(
                        "customer@example.com",
                        Role.CUSTOMER
                )));

        UserResponse response =
                authService.getCurrentUser("Customer@Example.com");

        assertEquals("customer@example.com", response.email());
        assertEquals("CUSTOMER", response.role());
        verify(userRepository).findByEmail(eq("customer@example.com"));
    }

    private static User user(String email, Role role) {

        User user = new User();
        user.setName("Customer");
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setRole(role);
        return user;
    }
}
