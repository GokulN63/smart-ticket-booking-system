package com.smartticket.common.response;

import com.smartticket.common.constants.CommonConstants;
import com.smartticket.common.util.DateTimeUtil;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp
) {

    public static <T> ApiResponse<T> success(T data) {

        return success(
                CommonConstants.DEFAULT_SUCCESS_MESSAGE,
                data
        );
    }

    public static <T> ApiResponse<T> success(
            String message,
            T data
    ) {

        return new ApiResponse<>(
                true,
                message,
                data,
                DateTimeUtil.nowUtc()
        );
    }
}