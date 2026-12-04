package com.ebp.identity.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleSaveDTO {

    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "[a-z0-9_-]{2,32}", message = "角色编码只能包含小写字母、数字、下划线和中划线，长度 2-32")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 128, message = "角色名称不能超过 128 个字符")
    private String roleName;

    private Integer dataScope = 1;

    private Integer status = 1;

    @Size(max = 255)
    private String remark;
}
