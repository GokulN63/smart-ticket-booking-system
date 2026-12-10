package com.smartticket.common;

import com.smartticket.common.enums.ErrorCode;
import com.smartticket.common.exception.ResourceNotFoundException;
import com.smartticket.common.response.ApiResponse;
import com.smartticket.common.response.ErrorResponse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    void shouldCreateSuccessResponse() {

        ApiResponse<String> response =
                ApiResponse.success(
                        "Customer created",
                        "Customer 101"
                );

        assertTrue(response.success());

        assertEquals(
                "Customer created",
                response.message()
        );

        assertEquals(
                "Customer 101",
                response.data()
        );

        assertNotNull(response.timestamp());
    }

    @Test
    void shouldCreateDefaultSuccessResponse() {

        ApiResponse<Integer> response =
                ApiResponse.success(101);

        assertTrue(response.success());

        assertEquals(
                "Request completed successfully",
                response.message()
        );

        assertEquals(101, response.data());
    }

    @Test
    void shouldCreateErrorResponse() {

        ErrorResponse response = ErrorResponse.of(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Customer not found",
                "/api/customers/101"
        );

        assertFalse(response.success());

        assertEquals(404, response.status());

        assertEquals(
                "COM_404",
                response.errorCode()
        );

        assertTrue(response.errors().isEmpty());

        assertNotNull(response.timestamp());
    }

    @Test
    void shouldCreateResourceNotFoundException() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException(
                        "Customer",
                        "id",
                        101
                );

        assertEquals(
                ErrorCode.RESOURCE_NOT_FOUND,
                exception.getErrorCode()
        );

        assertEquals(
                "Customer not found with id: 101",
                exception.getMessage()
        );
    }
}