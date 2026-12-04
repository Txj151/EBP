-- 权限码补全（可重复执行）
-- 命名规范 {模块}:{对象}:{动作}，与 PermissionCodes 常量类保持一致。
-- 资源类型：1 菜单 2 按钮

INSERT INTO ebp_identity.iam_permission
    (id, tenant_id, permission_code, permission_name, resource_type, parent_code, sort_no,
     created_by, updated_by)
VALUES
-- 用户管理
(1000000000000001101, 0, 'iam:user:list', '用户管理-查看', 1, 'iam:user', 10, 0, 0),
(1000000000000001102, 0, 'iam:user:create', '用户管理-新增', 2, 'iam:user', 11, 0, 0),
(1000000000000001103, 0, 'iam:user:update', '用户管理-编辑', 2, 'iam:user', 12, 0, 0),
(1000000000000001104, 0, 'iam:user:delete', '用户管理-删除', 2, 'iam:user', 13, 0, 0),
(1000000000000001105, 0, 'iam:user:reset-password', '用户管理-重置密码', 2, 'iam:user', 14, 0, 0),
(1000000000000001106, 0, 'iam:user:assign-role', '用户管理-分配角色', 2, 'iam:user', 15, 0, 0),

-- 角色管理
(1000000000000001111, 0, 'iam:role:list', '角色管理-查看', 1, 'iam:role', 20, 0, 0),
(1000000000000001112, 0, 'iam:role:create', '角色管理-新增', 2, 'iam:role', 21, 0, 0),
(1000000000000001113, 0, 'iam:role:update', '角色管理-编辑', 2, 'iam:role', 22, 0, 0),
(1000000000000001114, 0, 'iam:role:delete', '角色管理-删除', 2, 'iam:role', 23, 0, 0),
(1000000000000001115, 0, 'iam:role:assign-permission', '角色管理-分配权限', 2, 'iam:role', 24, 0, 0),

-- 菜单管理
(1000000000000001121, 0, 'iam:menu:list', '菜单管理-查看', 1, 'iam:menu', 30, 0, 0),
(1000000000000001122, 0, 'iam:menu:create', '菜单管理-新增', 2, 'iam:menu', 31, 0, 0),
(1000000000000001123, 0, 'iam:menu:update', '菜单管理-编辑', 2, 'iam:menu', 32, 0, 0),
(1000000000000001124, 0, 'iam:menu:delete', '菜单管理-删除', 2, 'iam:menu', 33, 0, 0),

-- 租户管理
(1000000000000001131, 0, 'tenant:info:list', '租户管理-查看', 1, 'tenant:info', 40, 0, 0),
(1000000000000001132, 0, 'tenant:info:create', '租户管理-新增', 2, 'tenant:info', 41, 0, 0),
(1000000000000001133, 0, 'tenant:info:update', '租户管理-编辑', 2, 'tenant:info', 42, 0, 0),
(1000000000000001134, 0, 'tenant:info:toggle', '租户管理-启停', 2, 'tenant:info', 43, 0, 0),
(1000000000000001135, 0, 'tenant:info:delete', '租户管理-删除', 2, 'tenant:info', 44, 0, 0),

-- 字典管理
(1000000000000001141, 0, 'sys:dict:list', '字典管理-查看', 1, 'sys:dict', 50, 0, 0),
(1000000000000001142, 0, 'sys:dict:create', '字典管理-新增', 2, 'sys:dict', 51, 0, 0),
(1000000000000001143, 0, 'sys:dict:update', '字典管理-编辑', 2, 'sys:dict', 52, 0, 0),
(1000000000000001144, 0, 'sys:dict:delete', '字典管理-删除', 2, 'sys:dict', 53, 0, 0),

-- 其它业务模块（阶段 2 起启用）
(1000000000000001151, 0, 'org:department:list', '部门管理-查看', 1, 'org:department', 60, 0, 0),
(1000000000000001157, 0, 'org:department:create', '部门管理-新增', 2, 'org:department', 61, 0, 0),
(1000000000000001158, 0, 'org:department:update', '部门管理-编辑', 2, 'org:department', 62, 0, 0),
(1000000000000001159, 0, 'org:department:delete', '部门管理-删除', 2, 'org:department', 63, 0, 0),
(1000000000000001152, 0, 'txn:order:list', '订单管理-查看', 1, 'txn:order', 70, 0, 0),
(1000000000000001153, 0, 'wf:task:list', '我的待办-查看', 1, 'wf:task', 80, 0, 0),
(1000000000000001154, 0, 'msg:notification:list', '通知中心-查看', 1, 'msg:notification', 90, 0, 0),
(1000000000000001155, 0, 'bi:dashboard:view', '仪表盘-查看', 1, 'bi:dashboard', 100, 0, 0),
(1000000000000001156, 0, 'intg:app:list', '应用管理-查看', 1, 'intg:app', 110, 0, 0)
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name),
                        resource_type   = VALUES(resource_type),
                        parent_code     = VALUES(parent_code),
                        sort_no         = VALUES(sort_no);

-- 平台管理员兜底授权：即使超级管理员走角色码短路，也保留完整记录便于审计与降级排查
INSERT INTO ebp_identity.iam_role_permission
    (id, tenant_id, role_id, permission_code, created_by, updated_by)
SELECT 1000000000000002000 + ROW_NUMBER() OVER (ORDER BY p.permission_code),
       0,
       1000000000000000311,
       p.permission_code,
       0, 0
FROM ebp_identity.iam_permission p
WHERE p.deleted = 0
ON DUPLICATE KEY UPDATE tenant_id = VALUES(tenant_id);
