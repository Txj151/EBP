package com.ebp.identity.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RolePermissionDTO {

    /**
     * 全量覆盖角色权限：传空数组表示清空。
     */
    @NotNull(message = "权限列表不能为 null")
    private List<String> permissionCodes;
}
