package com.ebp.kernel.security;

/**
 * 权限编码常量。
 * <p>后端注解、种子数据、前端按钮权限均以此为唯一来源，避免字符串漂移。</p>
 * <p>命名规范：{@code {模块}:{对象}:{动作}}。</p>
 */
public final class PermissionCodes {

    // ---------- 用户管理 ----------
    public static final String USER_LIST = "iam:user:list";
    public static final String USER_CREATE = "iam:user:create";
    public static final String USER_UPDATE = "iam:user:update";
    public static final String USER_DELETE = "iam:user:delete";
    public static final String USER_RESET_PASSWORD = "iam:user:reset-password";
    public static final String USER_ASSIGN_ROLE = "iam:user:assign-role";

    // ---------- 角色管理 ----------
    public static final String ROLE_LIST = "iam:role:list";
    public static final String ROLE_CREATE = "iam:role:create";
    public static final String ROLE_UPDATE = "iam:role:update";
    public static final String ROLE_DELETE = "iam:role:delete";
    public static final String ROLE_ASSIGN_PERMISSION = "iam:role:assign-permission";

    // ---------- 菜单管理 ----------
    public static final String MENU_LIST = "iam:menu:list";
    public static final String MENU_CREATE = "iam:menu:create";
    public static final String MENU_UPDATE = "iam:menu:update";
    public static final String MENU_DELETE = "iam:menu:delete";

    // ---------- 租户管理 ----------
    public static final String TENANT_LIST = "tenant:info:list";
    public static final String TENANT_CREATE = "tenant:info:create";
    public static final String TENANT_UPDATE = "tenant:info:update";
    public static final String TENANT_TOGGLE = "tenant:info:toggle";
    public static final String TENANT_DELETE = "tenant:info:delete";

    // ---------- 平台字典 ----------
    public static final String DICT_LIST = "sys:dict:list";
    public static final String DICT_CREATE = "sys:dict:create";
    public static final String DICT_UPDATE = "sys:dict:update";
    public static final String DICT_DELETE = "sys:dict:delete";

    // ---------- 组织管理 ----------
    public static final String ORG_DEPARTMENT_LIST = "org:department:list";
    public static final String ORG_DEPARTMENT_CREATE = "org:department:create";
    public static final String ORG_DEPARTMENT_UPDATE = "org:department:update";
    public static final String ORG_DEPARTMENT_DELETE = "org:department:delete";

    // ---------- 其它业务模块（阶段 2 起启用） ----------
    public static final String TXN_ORDER_LIST = "txn:order:list";
    public static final String WF_TASK_LIST = "wf:task:list";
    public static final String MSG_NOTIFICATION_LIST = "msg:notification:list";
    public static final String BI_DASHBOARD_VIEW = "bi:dashboard:view";
    public static final String INTG_APP_LIST = "intg:app:list";

    private static final java.util.List<String> ALL = java.util.List.of(
            USER_LIST, USER_CREATE, USER_UPDATE, USER_DELETE, USER_RESET_PASSWORD, USER_ASSIGN_ROLE,
            ROLE_LIST, ROLE_CREATE, ROLE_UPDATE, ROLE_DELETE, ROLE_ASSIGN_PERMISSION,
            MENU_LIST, MENU_CREATE, MENU_UPDATE, MENU_DELETE,
            TENANT_LIST, TENANT_CREATE, TENANT_UPDATE, TENANT_TOGGLE, TENANT_DELETE,
            DICT_LIST, DICT_CREATE, DICT_UPDATE, DICT_DELETE,
            ORG_DEPARTMENT_LIST, ORG_DEPARTMENT_CREATE, ORG_DEPARTMENT_UPDATE, ORG_DEPARTMENT_DELETE,
            TXN_ORDER_LIST, WF_TASK_LIST, MSG_NOTIFICATION_LIST,
            BI_DASHBOARD_VIEW, INTG_APP_LIST);

    /**
     * 全部权限码，用于超级管理员授予。
     */
    public static java.util.List<String> all() {
        return ALL;
    }

    private PermissionCodes() {
    }
}
