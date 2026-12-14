package com.smartticket.customer_service.dto;

import java.time.Instant;

public record CustomerResponse(

    Long id,
    String firstName,
    String lastName,
    String phoneNumber,
    String city,
    Instant createdAt,
    Instant updatedAt

) {}