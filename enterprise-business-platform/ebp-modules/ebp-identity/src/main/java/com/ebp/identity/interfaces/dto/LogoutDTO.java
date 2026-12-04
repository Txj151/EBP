package com.ebp.identity.interfaces.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 登出请求体。访问令牌通过 Authorization 请求头传入，
 * 刷新令牌可选携带，用于同时撤销两类令牌。
 */
@Getter
@Setter
public class LogoutDTO {

    private String refreshToken;
}
