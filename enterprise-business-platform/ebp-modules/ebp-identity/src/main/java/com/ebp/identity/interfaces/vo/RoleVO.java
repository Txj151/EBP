package com.ebp.identity.interfaces.vo;

import com.ebp.identity.domain.model.Role;

public record RoleVO(String id, String roleCode, String roleName, Integer dataScope,
                     Integer status, String remark) {

    public static RoleVO from(Role role) {
        return new RoleVO(
                role.getId() == null ? null : String.valueOf(role.getId()),
                role.getRoleCode(),
                role.getRoleName(),
                role.getDataScope(),
                role.getStatus(),
                role.getRemark());
    }
}
