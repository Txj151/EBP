package com.ebp.common.api;

import com.ebp.common.trace.TraceContext;

public record Result<T>(String code, String message, T data, String traceId) {

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data,
                TraceContext.currentTraceId());
    }

    public static Result<Void> success() {
        return success(null);
    }

    public static <T> Result<T> failure(String code, String message) {
        return new Result<>(code, message, null, TraceContext.currentTraceId());
    }

    public static <T> Result<T> failure(ResultCode resultCode) {
        return failure(resultCode.getCode(), resultCode.getMessage());
    }
}
