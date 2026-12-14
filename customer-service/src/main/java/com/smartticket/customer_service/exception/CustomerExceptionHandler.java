package com.smartticket.customer_service.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class CustomerExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<?> handleNotFound(
            CustomerNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(CustomerAlreadyExistsException.class)
    public ResponseEntity<?> handleAlreadyExists(
            CustomerAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                    errors.put(
                        error.getField(),
                        error.getDefaultMessage()
                    )
                );

        return ResponseEntity.badRequest().body(
            Map.of(
                "timestamp", Instant.now(),
                "status", 400,
                "message", "Validation failed",
                "errors", errors
            )
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDatabaseConflict(
            DataIntegrityViolationException ex) {

        return buildResponse(
            HttpStatus.CONFLICT,
            "Customer data conflicts with existing records"
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<?> handleConcurrentUpdate(
            OptimisticLockingFailureException ex) {

        return buildResponse(
            HttpStatus.CONFLICT,
            "Profile was modified concurrently. Please retry."
        );
    }

    private ResponseEntity<?> buildResponse(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status).body(
            Map.of(
                "timestamp", Instant.now(),
                "status", status.value(),
                "message", message
            )
        );
    }
}