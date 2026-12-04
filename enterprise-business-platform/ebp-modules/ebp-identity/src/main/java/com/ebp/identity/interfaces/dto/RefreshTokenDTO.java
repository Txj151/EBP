package com.ebp.identity.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenDTO {

    @NotBlank(message = "缺少刷新令牌")
    private String refreshToken;
}
