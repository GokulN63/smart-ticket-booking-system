package com.smartticket.event_service.dto.request;

import jakarta.validation.constraints.*;

public record VenueRequest(

    @NotBlank
    @Size(max = 150)
    String name,

    @NotBlank
    @Size(max = 500)
    String address,

    @NotBlank
    @Size(max = 100)
    String city,

    @NotNull
    @Positive
    Integer capacity

) {}