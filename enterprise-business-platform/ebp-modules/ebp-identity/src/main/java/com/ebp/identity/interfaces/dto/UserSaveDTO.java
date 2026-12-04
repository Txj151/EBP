package com.ebp.identity.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSaveDTO {

    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "[a-zA-Z0-9_.-]{3,64}", message = "账号只能包含字母、数字、下划线、点和中划线，长度 3-64")
    private String username;

    /**
     * 创建时必填，更新时忽略（改密走独立接口）。
     */
    @Size(min = 8, max = 128, message = "密码长度 8-128")
    private String password;

    @Size(max = 64, message = "显示名称不能超过 64 个字符")
    private String displayName;

    @Size(max = 32)
    private String mobile;

    @Size(max = 128)
    private String email;

    private Integer status = 1;

    @NotEmpty(message = "至少分配一个角色")
    private List<Long> roleIds;
}
