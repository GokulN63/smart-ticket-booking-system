package com.smartticket.auth_service.security;

import com.smartticket.auth_service.config.SecurityConfig;
import com.smartticket.auth_service.controller.AuthController;
import com.smartticket.auth_service.controller.SecurityTestController;
import com.smartticket.auth_service.dto.response.AuthResponse;
import com.smartticket.auth_service.dto.response.UserResponse;
import com.smartticket.auth_service.exception.CustomAccessDeniedHandler;
import com.smartticket.auth_service.exception.JwtAuthenticationEntryPoint;
import com.smartticket.auth_service.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        SecurityTestController.class
})
@Import({
        SecurityConfig.class,
        JwtService.class,
        JwtAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class
})
@ActiveProfiles({"test", "dev"})
class SecurityIntegrationTest {

    private static final String TEST_SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final String TEST_ISSUER =
            "smart-ticket-auth-service-test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void registrationEndpointIsPublic() throws Exception {

        when(authService.register(any())).thenReturn(
                new UserResponse(
                        1L,
                        "Customer",
                        "customer@example.com",
                        "CUSTOMER",
                        LocalDateTime.now()
                )
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Customer",
                                  "email": "customer@example.com",
                                  "password": "Str0ng!Password"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void loginEndpointIsPublic() throws Exception {

        when(authService.login(any())).thenReturn(
                new AuthResponse(
                        "test-token",
                        "Bearer",
                        900,
                        "customer@example.com",
                        "CUSTOMER"
                )
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "customer@example.com",
                                  "password": "Str0ng!Password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken")
                        .value("test-token"));
    }

    @Test
    void protectedEndpointRejectsMissingJwt() throws Exception {

        mockMvc.perform(get("/api/customer/test"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointRejectsInvalidJwt() throws Exception {

        mockMvc.perform(get("/api/customer/test")
                        .header("Authorization", "Bearer invalid.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointRejectsExpiredJwt() throws Exception {

        UserDetails user = user("customer@example.com", "CUSTOMER");
        JwtService expiredTokenService = new JwtService(
                TEST_SECRET,
                -60_000L,
                TEST_ISSUER
        );
        String expiredToken = expiredTokenService.generateToken(user);

        mockMvc.perform(get("/api/customer/test")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void customerCanAccessCustomerEndpoint() throws Exception {

        String token = tokenFor("customer@example.com", "CUSTOMER");

        mockMvc.perform(get("/api/customer/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Customer access granted"));
    }

    @Test
    void adminCanAccessAdminEndpoint() throws Exception {

        String token = tokenFor("admin@example.com", "ADMIN");

        mockMvc.perform(get("/api/admin/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Admin access granted"));
    }

    @Test
    void customerIsForbiddenFromAdminEndpoint() throws Exception {

        String token = tokenFor("customer@example.com", "CUSTOMER");

        mockMvc.perform(get("/api/admin/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminIsForbiddenFromCustomerEndpoint() throws Exception {

        String token = tokenFor("admin@example.com", "ADMIN");

        mockMvc.perform(get("/api/customer/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    private String tokenFor(String username, String role) {

        UserDetails user = user(username, role);
        when(userDetailsService.loadUserByUsername(username))
                .thenReturn(user);
        return jwtService.generateToken(user);
    }

    private static UserDetails user(String username, String role) {

        return User.withUsername(username)
                .password("encoded-password")
                .roles(role)
                .build();
    }
}
