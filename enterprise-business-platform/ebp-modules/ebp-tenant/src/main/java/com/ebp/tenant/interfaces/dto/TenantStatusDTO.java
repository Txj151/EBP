package com.ebp.tenant.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantStatusDTO {

    @NotNull(message = "状态不能为空")
    private Integer status;
}
