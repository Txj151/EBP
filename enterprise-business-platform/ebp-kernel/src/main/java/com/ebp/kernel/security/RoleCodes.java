package com.ebp.kernel.security;

/**
 * 角色编码常量。
 */
public final class RoleCodes {

    /**
     * 平台管理员：拥有全部权限，不受权限码列表约束。
     */
    public static final String PLATFORM_ADMIN = "platform_admin";

    /**
     * 租户管理员。
     */
    public static final String TENANT_ADMIN = "tenant_admin";

    /**
     * 只读用户。
     */
    public static final String VIEWER = "viewer";

    private RoleCodes() {
    }
}
