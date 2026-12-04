package com.ebp.common.api;

public enum ResultCode {

    SUCCESS("SUCCESS", "操作成功"),
    VALIDATION_ERROR("VALIDATION_ERROR", "参数校验失败"),
    BUSINESS_ERROR("BUSINESS_ERROR", "业务处理失败"),
    SYSTEM_ERROR("SYSTEM_ERROR", "系统异常，请稍后重试"),
    UNAUTHORIZED("AUTH_UNAUTHORIZED", "未认证或登录已过期"),
    FORBIDDEN("AUTH_FORBIDDEN", "无权访问该资源"),
    RESOURCE_NOT_FOUND("NOT_FOUND", "资源不存在");

    private final String code;
    private final String message;

    ResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
