package com.smartticket.event_service.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record EventRequest(

    @NotBlank(message = "Event title is required")
    @Size(max = 200)
    String title,

    @NotBlank
    @Size(max = 2000)
    String description,

    @NotNull
    @Positive
    Long categoryId,

    @NotNull
    @Positive
    Long venueId,

    @NotNull
    @Future
    Instant startTime,

    @NotNull
    @Future
    Instant endTime,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    BigDecimal ticketPrice,

    @NotNull
    @Positive
    Integer totalTickets

) {}