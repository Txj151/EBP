-- 平台字典种子数据（可重复执行）
-- 状态、类型等编码集中在此，业务代码禁止硬编码魔法数字。

INSERT INTO sys_dict_type (id, tenant_id, dict_code, dict_name, remark)
VALUES (1000000000000000001, 0, 'tenant_status', '租户状态', '租户信息状态'),
       (1000000000000000002, 0, 'iam_user_status', '用户状态', '用户账号状态'),
       (1000000000000000003, 0, 'iam_role_status', '角色状态', '角色启用状态'),
       (1000000000000000004, 0, 'iam_data_scope', '数据范围', '角色可访问的数据范围'),
       (1000000000000000005, 0, 'txn_order_status', '订单状态', '交易订单状态')
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name),
                        remark    = VALUES(remark);

INSERT INTO sys_dict_item (id, tenant_id, dict_code, item_value, item_label, sort_no)
VALUES (1000000000000000101, 0, 'tenant_status', '0', '待开通', 1),
       (1000000000000000102, 0, 'tenant_status', '1', '正常', 2),
       (1000000000000000103, 0, 'tenant_status', '2', '停用', 3),
       (1000000000000000104, 0, 'tenant_status', '3', '已注销', 4),

       (1000000000000000111, 0, 'iam_user_status', '0', '停用', 1),
       (1000000000000000112, 0, 'iam_user_status', '1', '正常', 2),
       (1000000000000000113, 0, 'iam_user_status', '2', '锁定', 3),

       (1000000000000000121, 0, 'iam_role_status', '0', '停用', 1),
       (1000000000000000122, 0, 'iam_role_status', '1', '正常', 2),

       (1000000000000000131, 0, 'iam_data_scope', '1', '仅本人', 1),
       (1000000000000000132, 0, 'iam_data_scope', '2', '本部门', 2),
       (1000000000000000133, 0, 'iam_data_scope', '3', '本部门及下级', 3),
       (1000000000000000134, 0, 'iam_data_scope', '4', '全租户', 4),

       (1000000000000000141, 0, 'txn_order_status', '0', '草稿', 1),
       (1000000000000000142, 0, 'txn_order_status', '1', '待支付', 2),
       (1000000000000000143, 0, 'txn_order_status', '2', '已支付', 3),
       (1000000000000000144, 0, 'txn_order_status', '3', '已发货', 4),
       (1000000000000000145, 0, 'txn_order_status', '4', '已完成', 5),
       (1000000000000000146, 0, 'txn_order_status', '9', '已取消', 9)
ON DUPLICATE KEY UPDATE item_label = VALUES(item_label),
                        sort_no    = VALUES(sort_no);
