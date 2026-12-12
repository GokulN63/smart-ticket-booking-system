package com.smartticket.auth_service.service.impl;

import com.smartticket.auth_service.dto.request.*;
import com.smartticket.auth_service.dto.response.*;

import com.smartticket.auth_service.entity.User;
import com.smartticket.auth_service.enums.Role;

import com.smartticket.auth_service.exception
        .EmailAlreadyExistsException;

import com.smartticket.auth_service.repository.UserRepository;
import com.smartticket.auth_service.security.JwtService;
import com.smartticket.auth_service.service.AuthService;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.security.authentication
        .AuthenticationManager;

import org.springframework.security.authentication
        .UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails
        .UsernameNotFoundException;

import org.springframework.security.crypto.password
        .PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {

            throw new EmailAlreadyExistsException(
                "Email is already registered"
            );
        }

        validatePasswordLength(request.password());

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(email);

        user.setPassword(
            passwordEncoder.encode(request.password())
        );

        user.setRole(Role.CUSTOMER);

        try {

            User savedUser =
                    userRepository.saveAndFlush(user);

            return mapToUserResponse(savedUser);

        } catch (DataIntegrityViolationException exception) {

            if (exception.getMostSpecificCause()
                    .getMessage() != null &&
                exception.getMostSpecificCause()
                    .getMessage()
                    .contains("uk_users_email")) {

                throw new EmailAlreadyExistsException(
                    "Email is already registered"
                );
            }

            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.email());

        validatePasswordLength(request.password());

        Authentication authentication =
                authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                email,
                request.password()
            )
        );
        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "User not found"
                    )
                );

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
            token,
            "Bearer",
            jwtService.getExpiration() / 1000,
            user.getEmail(),
            user.getRole().name()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(
                normalizeEmail(email)
            )
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "User not found"
                )
            );

        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name(),
            user.getCreatedAt()
        );
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePasswordLength(String password) {

        if (password.getBytes(StandardCharsets.UTF_8)
                .length > 72) {

            throw new IllegalArgumentException(
                "Password must not exceed 72 UTF-8 bytes"
            );
        }
    }
}