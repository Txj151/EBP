-- 身份模块种子数据（可重复执行）
-- 演示账号：admin / Admin@123
-- 密码为 PBKDF2-HMAC-SHA256 派生结果，格式 pbkdf2$iterations$salt$hash。
-- 生产环境禁止使用此账号，首次部署须强制改密。

INSERT INTO ebp_identity.iam_user
    (id, tenant_id, username, password_hash, display_name, status, attributes_version, created_by, updated_by)
VALUES (1000000000000000301, 0, 'admin',
        'pbkdf2$120000$ZWJwLWRlbW8tc2FsdC0wMQ==$h7EY3gXrQsHAcEqK2byZCAhU/oIAINaCgAcvdZz4PL4=',
        '平台管理员', 1, 1, 0, 0)
ON DUPLICATE KEY UPDATE display_name  = VALUES(display_name),
                        password_hash = VALUES(password_hash),
                        status        = VALUES(status);

INSERT INTO ebp_identity.iam_role
    (id, tenant_id, role_code, role_name, data_scope, status, remark, created_by, updated_by)
VALUES (1000000000000000311, 0, 'platform_admin', '平台管理员', 4, 1, '拥有全部权限', 0, 0),
       (1000000000000000312, 0, 'tenant_admin', '租户管理员', 3, 1, '租户内全部权限（组织范围）', 0, 0),
       (1000000000000000313, 0, 'viewer', '只读用户', 1, 1, '仅可查看', 0, 0)
ON DUPLICATE KEY UPDATE role_name  = VALUES(role_name),
                        data_scope = VALUES(data_scope),
                        status     = VALUES(status),
                        remark     = VALUES(remark);

INSERT INTO ebp_identity.iam_permission
    (id, tenant_id, permission_code, permission_name, resource_type, parent_code, sort_no, created_by, updated_by)
VALUES (1000000000000000321, 0, 'iam:user:list', '用户管理', 1, '', 10, 0, 0),
       (1000000000000000322, 0, 'tenant:info:list', '租户管理', 1, '', 20, 0, 0),
       (1000000000000000323, 0, 'org:department:list', '部门管理', 1, '', 30, 0, 0),
       (1000000000000000324, 0, 'txn:order:list', '订单管理', 1, '', 40, 0, 0),
       (1000000000000000325, 0, 'wf:task:list', '我的待办', 1, '', 50, 0, 0),
       (1000000000000000326, 0, 'msg:notification:list', '通知中心', 1, '', 60, 0, 0),
       (1000000000000000327, 0, 'bi:dashboard:view', '仪表盘', 1, '', 70, 0, 0),
       (1000000000000000328, 0, 'intg:app:list', '应用管理', 1, '', 80, 0, 0),
       (1000000000000000329, 0, 'sys:dict:list', '字典管理', 1, '', 90, 0, 0)
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name),
                        sort_no         = VALUES(sort_no);

INSERT INTO ebp_identity.iam_user_role (id, tenant_id, user_id, role_id, created_by, updated_by)
VALUES (1000000000000000331, 0, 1000000000000000301, 1000000000000000311, 0, 0)
ON DUPLICATE KEY UPDATE tenant_id = VALUES(tenant_id);

INSERT INTO ebp_identity.iam_role_permission
    (id, tenant_id, role_id, permission_code, created_by, updated_by)
VALUES (1000000000000000341, 0, 1000000000000000311, 'iam:user:list', 0, 0),
       (1000000000000000342, 0, 1000000000000000311, 'tenant:info:list', 0, 0),
       (1000000000000000343, 0, 1000000000000000311, 'org:department:list', 0, 0),
       (1000000000000000344, 0, 1000000000000000311, 'txn:order:list', 0, 0),
       (1000000000000000345, 0, 1000000000000000311, 'wf:task:list', 0, 0),
       (1000000000000000346, 0, 1000000000000000311, 'msg:notification:list', 0, 0),
       (1000000000000000347, 0, 1000000000000000311, 'bi:dashboard:view', 0, 0),
       (1000000000000000348, 0, 1000000000000000311, 'intg:app:list', 0, 0),
       (1000000000000000349, 0, 1000000000000000311, 'sys:dict:list', 0, 0),
       (1000000000000000350, 0, 1000000000000000313, 'bi:dashboard:view', 0, 0),
       (1000000000000000351, 0, 1000000000000000313, 'txn:order:list', 0, 0)
ON DUPLICATE KEY UPDATE tenant_id = VALUES(tenant_id);
