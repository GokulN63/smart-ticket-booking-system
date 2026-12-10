package com.smartticket.auth_service.dto.response;

public record AuthResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    Long userId,
    String email,
    String role
) {
}