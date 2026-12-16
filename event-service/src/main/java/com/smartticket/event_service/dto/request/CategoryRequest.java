package com.smartticket.event_service.dto.request;

import jakarta.validation.constraints.*;

public record CategoryRequest(

    @NotBlank(message = "Category name is required")
    @Size(max = 100)
    String name,

    @Size(max = 500)
    String description

) {}