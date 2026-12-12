package com.smartticket.auth_service.dto.response;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        String role

) {
}