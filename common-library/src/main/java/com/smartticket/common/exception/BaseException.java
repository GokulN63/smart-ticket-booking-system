package com.smartticket.common.exception;

import com.smartticket.common.enums.ErrorCode;

import java.util.Objects;

public abstract class BaseException
        extends RuntimeException {

    private final ErrorCode errorCode;

    protected BaseException(ErrorCode errorCode) {

        this(errorCode, errorCode.getMessage());
    }

    protected BaseException(
            ErrorCode errorCode,
            String message
    ) {

        super(message);

        this.errorCode =
                Objects.requireNonNull(errorCode);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}