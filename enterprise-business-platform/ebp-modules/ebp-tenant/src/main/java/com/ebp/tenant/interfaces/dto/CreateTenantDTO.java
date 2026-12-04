package com.ebp.tenant.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTenantDTO {

    @NotBlank
    @Pattern(regexp = "[a-z0-9-]{2,32}", message = "租户编码只能包含小写字母、数字和中划线，长度 2-32")
    private String tenantCode;

    @NotBlank
    @Size(max = 128)
    private String tenantName;

    @Size(max = 64)
    private String contactName;

    @Size(max = 32)
    private String contactPhone;
}
