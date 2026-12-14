package com.smartticket.customer_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name is too long")
    String firstName,

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name is too long")
    String lastName,

    @NotBlank(message = "Phone number is required")
    @Pattern(
        regexp = "^\\+?[1-9][0-9]{9,14}$",
        message = "Enter a valid phone number"
    )
    String phoneNumber,

    @Size(max = 100, message = "City is too long")
    String city

) {}