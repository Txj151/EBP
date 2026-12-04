package com.ebp.tenant.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTenantDTO {

    @NotBlank(message = "租户名称不能为空")
    @Size(max = 128, message = "租户名称不能超过 128 个字符")
    private String tenantName;

    @Size(max = 64)
    private String contactName;

    @Size(max = 32)
    private String contactPhone;
}
