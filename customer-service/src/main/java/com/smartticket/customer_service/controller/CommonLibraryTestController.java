package com.smartticket.customer_service.controller;

import com.smartticket.common.exception.BadRequestException;
import com.smartticket.common.exception.ConflictException;
import com.smartticket.common.exception.ResourceNotFoundException;
import com.smartticket.common.response.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test/common")
public class CommonLibraryTestController {

    @GetMapping("/success")
    public ApiResponse<String> success() {

        return ApiResponse.success(
                "Common library connected successfully",
                "Customer Service"
        );
    }

    @GetMapping("/not-found")
    public ApiResponse<String> notFound() {

        throw new ResourceNotFoundException(
                "Customer",
                "id",
                101
        );
    }

    @GetMapping("/bad-request")
    public ApiResponse<String> badRequest() {

        throw new BadRequestException(
                "Invalid customer request"
        );
    }

    @GetMapping("/conflict")
    public ApiResponse<String> conflict() {

        throw new ConflictException(
                "Customer email already exists"
        );
    }

    @PostMapping("/validate")
    public ApiResponse<String> validate(
            @Valid @RequestBody TestRequest request
    ) {

        return ApiResponse.success(
                "Validation successful",
                request.name()
        );
    }

    public record TestRequest(

            @NotBlank(message = "Name is required")
            String name,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            String email

    ) {
    }
}