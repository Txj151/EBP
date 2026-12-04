package com.ebp.common.exception;

import com.ebp.common.api.ResultCode;

public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        this(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
