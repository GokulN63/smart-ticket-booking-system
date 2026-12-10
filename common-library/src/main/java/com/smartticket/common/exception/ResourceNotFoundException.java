package com.smartticket.common.exception;

import com.smartticket.common.enums.ErrorCode;

public class ResourceNotFoundException
        extends BaseException {

    public ResourceNotFoundException(String message) {

        super(
                ErrorCode.RESOURCE_NOT_FOUND,
                message
        );
    }

    public ResourceNotFoundException(
            String resource,
            String field,
            Object value
    ) {

        this(
                String.format(
                        "%s not found with %s: %s",
                        resource,
                        field,
                        value
                )
        );
    }
}