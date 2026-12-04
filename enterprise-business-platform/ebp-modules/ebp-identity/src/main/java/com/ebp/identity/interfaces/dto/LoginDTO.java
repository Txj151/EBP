package com.ebp.identity.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginDTO {

    @NotBlank(message = "请输入账号")
    @Size(max = 64)
    private String username;

    @NotBlank(message = "请输入密码")
    @Size(max = 128)
    private String password;
}
