package com.smartticket.common.response;

import com.smartticket.common.enums.ErrorCode;
import com.smartticket.common.util.DateTimeUtil;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        boolean success,
        String errorCode,
        String message,
        int status,
        String path,
        Instant timestamp,
        List<FieldErrorDetail> errors
) {

    public ErrorResponse {
        errors = errors == null
                ? List.of()
                : List.copyOf(errors);
    }

    public static ErrorResponse of(
            ErrorCode errorCode,
            String message,
            String path
    ) {

        return of(
                errorCode,
                message,
                path,
                List.of()
        );
    }

    public static ErrorResponse of(
            ErrorCode errorCode,
            String message,
            String path,
            List<FieldErrorDetail> errors
    ) {

        return new ErrorResponse(
                false,
                errorCode.getCode(),
                message,
                errorCode.getHttpStatus().value(),
                path,
                DateTimeUtil.nowUtc(),
                errors
        );
    }
}