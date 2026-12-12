package com.smartticket.auth_service.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Profile("dev")
public class SecurityTestController {

    @GetMapping("/customer/test")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Map<String, String> customerTest() {

        return Map.of(
                "message", "Customer access granted"
        );
    }

    @GetMapping("/admin/test")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminTest() {

        return Map.of(
                "message", "Admin access granted"
        );
    }
}