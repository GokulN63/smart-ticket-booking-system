package com.smartticket.common.enums;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    BAD_REQUEST(
            "COM_400",
            HttpStatus.BAD_REQUEST,
            "Invalid request"
    ),

    UNAUTHORIZED(
            "COM_401",
            HttpStatus.UNAUTHORIZED,
            "Authentication required"
    ),

    FORBIDDEN(
            "COM_403",
            HttpStatus.FORBIDDEN,
            "Access denied"
    ),

    RESOURCE_NOT_FOUND(
            "COM_404",
            HttpStatus.NOT_FOUND,
            "Resource not found"
    ),

    METHOD_NOT_ALLOWED(
            "COM_405",
            HttpStatus.METHOD_NOT_ALLOWED,
            "HTTP method not allowed"
    ),

    CONFLICT(
            "COM_409",
            HttpStatus.CONFLICT,
            "Resource already exists or conflicts"
    ),

    UNSUPPORTED_MEDIA_TYPE(
            "COM_415",
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Unsupported media type"
    ),

    VALIDATION_ERROR(
            "COM_422",
            HttpStatus.BAD_REQUEST,
            "Request validation failed"
    ),

    INTERNAL_SERVER_ERROR(
            "COM_500",
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
    );

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;

    ErrorCode(
            String code,
            HttpStatus httpStatus,
            String message
    ) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getMessage() {
        return message;
    }
}