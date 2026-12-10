package com.smartticket.auth_service.dto.response;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
    Instant timestamp,
    int status,
    String message,
    String path,
    Map<String, String> errors
) {
}