package com.smartticket.auth_service.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100,
          message = "Name must contain 2 to 100 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 254)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72,
          message = "Password must contain 8 to 72 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s])\\S+$",
        message = "Password must contain uppercase, lowercase, number and special character without spaces"
    )
    String password

) {
}