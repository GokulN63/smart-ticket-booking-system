package com.smartticket.auth_service.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    private static final String SECRET =
            Base64.getEncoder().encodeToString(new byte[32]);

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(
                SECRET,
                900000L,
                "smart-ticket-auth-service"
        );

        userDetails = User.builder()
                .username("customer@example.com")
                .password("test-password")
                .roles("CUSTOMER")
                .build();
    }

    @Test
    void shouldGenerateJwtToken() {

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void shouldExtractCorrectUsername() {

        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("customer@example.com", username);
    }

    @Test
    void shouldValidateCorrectToken() {

        String token = jwtService.generateToken(userDetails);

        assertTrue(
                jwtService.isTokenValid(
                        jwtService.parseToken(token),
                        userDetails
                )
        );
    }

    @Test
    void shouldRejectTokenForDifferentUser() {

        String token = jwtService.generateToken(userDetails);

        UserDetails anotherUser = User.builder()
                .username("another@example.com")
                .password("test-password")
                .roles("CUSTOMER")
                .build();

        assertFalse(
                jwtService.isTokenValid(
                        jwtService.parseToken(token),
                        anotherUser
                )
        );
    }

    @Test
    void shouldRejectMalformedToken() {

        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername(
                        "invalid.jwt.token"
                )
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        JwtService expiredJwtService = new JwtService(
                SECRET,
                -60000L,
                "smart-ticket-auth-service"
        );

        String token =
                expiredJwtService.generateToken(userDetails);

        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername(token)
        );
    }

    @Test
    void shouldRejectTokenSignedWithDifferentKey() {

        byte[] differentKey = new byte[32];
        differentKey[0] = 1;

        String differentSecret =
                Base64.getEncoder().encodeToString(differentKey);

        JwtService anotherJwtService = new JwtService(
                differentSecret,
                900000L,
                "smart-ticket-auth-service"
        );

        String token = jwtService.generateToken(userDetails);

        assertThrows(
                JwtException.class,
                () -> anotherJwtService.parseToken(token)
        );
    }
}