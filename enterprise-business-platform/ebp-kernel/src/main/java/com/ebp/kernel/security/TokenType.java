package com.ebp.kernel.security;

/**
 * 令牌类型。访问令牌用于业务请求，刷新令牌仅用于换取新的访问令牌。
 */
public enum TokenType {

    ACCESS("access"),

    REFRESH("refresh");

    private final String code;

    TokenType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TokenType fromCode(String code) {
        for (TokenType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
