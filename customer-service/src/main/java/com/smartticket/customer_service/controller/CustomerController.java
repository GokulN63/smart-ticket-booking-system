package com.smartticket.customer_service.controller;

import com.smartticket.customer_service.dto.CustomerRequest;
import com.smartticket.customer_service.dto.CustomerResponse;
import com.smartticket.customer_service.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/me")
    public ResponseEntity<CustomerResponse> createProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse response =
            customerService.createProfile(
                jwt.getSubject(),
                request
            );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getProfile(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
            customerService.getProfile(jwt.getSubject())
        );
    }

    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerRequest request) {

        return ResponseEntity.ok(
            customerService.updateProfile(
                jwt.getSubject(),
                request
            )
        );
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteProfile(
            @AuthenticationPrincipal Jwt jwt) {

        customerService.deleteProfile(jwt.getSubject());

        return ResponseEntity.noContent().build();
    }
}