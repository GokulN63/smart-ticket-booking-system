package com.smartticket.auth_service.controller;

import com.smartticket.auth_service.dto.request.*;
import com.smartticket.auth_service.dto.response.*;
import com.smartticket.auth_service.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
            authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication) {

        return ResponseEntity.ok(
            authService.getCurrentUser(
                authentication.getName()
            )
        );
    }

    @GetMapping("/admin/check")
    public ResponseEntity<Map<String, String>>
            checkAdminAccess() {

        return ResponseEntity.ok(
            Map.of(
                "message", "Admin access granted"
            )
        );
    }
}