-- 租户种子数据（可重复执行）
-- tenant_id = 0 表示平台级记录，与规范 5.3.2 一致。

INSERT INTO ebp_tenant.tenant_info
    (id, tenant_id, tenant_code, tenant_name, status, contact_name, contact_phone,
     attributes_version, created_by, updated_by)
VALUES (1000000000000000201, 0, 'demo-tenant', '演示租户', 1, '张三', '13800138000', 1, 0, 0),
       (1000000000000000202, 0, 'acme-corp', 'Acme 集团', 1, '李四', '13900139000', 1, 0, 0),
       (1000000000000000203, 0, 'beta-trial', 'Beta 试用租户', 0, '王五', '13700137000', 1, 0, 0)
ON DUPLICATE KEY UPDATE tenant_name   = VALUES(tenant_name),
                        status        = VALUES(status),
                        contact_name  = VALUES(contact_name),
                        contact_phone = VALUES(contact_phone);
