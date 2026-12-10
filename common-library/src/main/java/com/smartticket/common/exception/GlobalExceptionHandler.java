package com.smartticket.common.exception;

import com.smartticket.common.enums.ErrorCode;
import com.smartticket.common.response.ErrorResponse;
import com.smartticket.common.response.FieldErrorDetail;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    // 1. Custom business exceptions
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(
            BaseException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                ex.getErrorCode(),
                ex.getMessage(),
                request
        );
    }

    // 2. Request body validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        List<FieldErrorDetail> errors =
                ex.getBindingResult()
                        .getAllErrors()
                        .stream()
                        .map(error -> {

                            String field =
                                    error instanceof
                                            org.springframework.validation.FieldError fieldError
                                            ? fieldError.getField()
                                            : error.getObjectName();

                            return new FieldErrorDetail(
                                    field,
                                    error.getDefaultMessage()
                            );
                        })
                        .toList();

        ErrorCode code = ErrorCode.VALIDATION_ERROR;

        ErrorResponse response = ErrorResponse.of(
                code,
                code.getMessage(),
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .status(code.getHttpStatus())
                .body(response);
    }

    // 3. Constraint validation
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {

        List<FieldErrorDetail> errors =
                ex.getConstraintViolations()
                        .stream()
                        .map(violation ->
                                new FieldErrorDetail(
                                        violation.getPropertyPath()
                                                .toString(),
                                        violation.getMessage()
                                )
                        )
                        .toList();

        ErrorCode code = ErrorCode.VALIDATION_ERROR;

        ErrorResponse response = ErrorResponse.of(
                code,
                code.getMessage(),
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .status(code.getHttpStatus())
                .body(response);
    }

    // 4. Controller method validation
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest request
    ) {

        if (ex.isForReturnValue()) {

            log.error("Controller return validation failed", ex);

            return buildResponse(
                    ErrorCode.INTERNAL_SERVER_ERROR,
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                    request
            );
        }

        return buildResponse(
                ErrorCode.VALIDATION_ERROR,
                ErrorCode.VALIDATION_ERROR.getMessage(),
                request
        );
    }

    // 5. Invalid JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                ErrorCode.BAD_REQUEST,
                "Malformed or invalid JSON request",
                request
        );
    }

    // 6. Invalid parameter type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                ErrorCode.BAD_REQUEST,
                "Invalid value for parameter: " + ex.getName(),
                request
        );
    }

    // 7. Missing request parameter
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                ErrorCode.BAD_REQUEST,
                "Missing parameter: " + ex.getParameterName(),
                request
        );
    }

    // 8. Invalid HTTP method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {

        ErrorCode code = ErrorCode.METHOD_NOT_ALLOWED;

        return ResponseEntity
                .status(code.getHttpStatus())
                .headers(ex.getHeaders())
                .body(ErrorResponse.of(
                        code,
                        code.getMessage(),
                        request.getRequestURI()
                ));
    }

    // 9. Unsupported content type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {

        ErrorCode code = ErrorCode.UNSUPPORTED_MEDIA_TYPE;

        return ResponseEntity
                .status(code.getHttpStatus())
                .headers(ex.getHeaders())
                .body(ErrorResponse.of(
                        code,
                        code.getMessage(),
                        request.getRequestURI()
                ));
    }

    // 10. Unknown endpoint
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Requested endpoint not found",
                request
        );
    }

    // 11. Preserve Spring HTTP exceptions
    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ErrorResponse> handleSpringException(
            ErrorResponseException ex,
            HttpServletRequest request
    ) {

        int status = ex.getStatusCode().value();

        ErrorResponse response = new ErrorResponse(
        false,
        "HTTP_" + status,
        status >= 500
                ? "An unexpected error occurred"
                : "Request could not be completed",
        status,
        request.getRequestURI(),
        java.time.Instant.now(),
        List.of()
        );

        return ResponseEntity
                .status(ex.getStatusCode())
                .headers(ex.getHeaders())
                .body(response);
    }

    // 12. Unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception ex,
            HttpServletRequest request
    ) {

        log.error(
                "Unhandled exception at {}",
                request.getRequestURI(),
                ex
        );

        return buildResponse(
                ErrorCode.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                request
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            ErrorCode code,
            String message,
            HttpServletRequest request
    ) {

        ErrorResponse response = ErrorResponse.of(
                code,
                message,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(code.getHttpStatus())
                .body(response);
    }
}