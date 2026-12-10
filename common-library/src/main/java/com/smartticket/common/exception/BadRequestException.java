package com.smartticket.common.exception;

import com.smartticket.common.enums.ErrorCode;

public class BadRequestException
        extends BaseException {

    public BadRequestException(String message) {

        super(
                ErrorCode.BAD_REQUEST,
                message
        );
    }
}