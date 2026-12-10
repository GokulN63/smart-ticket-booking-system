package com.smartticket.common.exception;

import com.smartticket.common.enums.ErrorCode;

public class ConflictException
        extends BaseException {

    public ConflictException(String message) {

        super(
                ErrorCode.CONFLICT,
                message
        );
    }
}