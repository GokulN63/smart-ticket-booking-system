package com.smartticket.event_service.dto.response;

import com.smartticket.event_service.enums.EventStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record EventResponse(

    Long id,
    String title,
    String description,
    CategoryResponse category,
    VenueResponse venue,
    Instant startTime,
    Instant endTime,
    BigDecimal ticketPrice,
    Integer totalTickets,
    EventStatus status,
    Instant createdAt,
    Instant updatedAt

) {}