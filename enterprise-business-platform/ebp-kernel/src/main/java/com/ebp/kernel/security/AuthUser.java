package com.ebp.kernel.security;

import java.util.List;

/**
 * 鉴权所需的用户快照。
 *
 * @param userId      用户 ID
 * @param tenantId    租户 ID
 * @param username    登录账号
 * @param enabled     账号是否启用（status == 1 且未删除）
 * @param roleCodes   角色编码
 * @param permissions 权限编码
 */
public record AuthUser(long userId, long tenantId, String username, boolean enabled,
                       List<String> roleCodes, List<String> permissions) {

    public boolean isPlatformAdmin() {
        return roleCodes != null && roleCodes.contains(RoleCodes.PLATFORM_ADMIN);
    }
}
