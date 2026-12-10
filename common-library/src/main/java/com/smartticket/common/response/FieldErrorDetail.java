package com.smartticket.common.response;

public record FieldErrorDetail(
        String field,
        String message
) {
}