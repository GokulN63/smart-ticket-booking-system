package com.smartticket.event_service.dto.response;

public record CategoryResponse(
    Long id,
    String name,
    String description
) {}