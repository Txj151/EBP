-- 组织模块种子数据（可重复执行）

INSERT INTO ebp_organization.org_department
    (id, tenant_id, parent_id, dept_code, dept_name, leader_id, sort_no, status,
     attributes_version, created_by, updated_by)
VALUES (1000000000000003001, 0, 0, 'HQ', '总部', 0, 1, 1, 1, 0, 0),
       (1000000000000003002, 0, 1000000000000003001, 'TECH', '技术部', 0, 10, 1, 1, 0, 0),
       (1000000000000003003, 0, 1000000000000003001, 'SALES', '销售部', 0, 20, 1, 1, 0, 0),
       (1000000000000003004, 0, 1000000000000003002, 'PLATFORM', '平台组', 0, 1, 1, 1, 0, 0),
       (1000000000000003005, 0, 1000000000000003002, 'DATA', '数据组', 0, 2, 1, 1, 0, 0)
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name),
                        parent_id = VALUES(parent_id),
                        sort_no   = VALUES(sort_no),
                        status    = VALUES(status);

INSERT INTO ebp_organization.org_position
    (id, tenant_id, position_code, position_name, sort_no, status, remark, created_by, updated_by)
VALUES (1000000000000003011, 0, 'ENGINEER', '工程师', 10, 1, '', 0, 0),
       (1000000000000003012, 0, 'SENIOR_ENGINEER', '高级工程师', 20, 1, '', 0, 0),
       (1000000000000003013, 0, 'MANAGER', '部门经理', 30, 1, '', 0, 0),
       (1000000000000003014, 0, 'SALES_REP', '销售代表', 40, 1, '', 0, 0)
ON DUPLICATE KEY UPDATE position_name = VALUES(position_name),
                        sort_no       = VALUES(sort_no),
                        status        = VALUES(status);

-- 演示账号归属技术部/平台组
INSERT INTO ebp_organization.org_member
    (id, tenant_id, user_id, dept_id, position_id, is_primary, created_by, updated_by)
VALUES (1000000000000003021, 0, 1000000000000000301, 1000000000000003004, 1000000000000003011, 1, 0, 0)
ON DUPLICATE KEY UPDATE dept_id     = VALUES(dept_id),
                        position_id = VALUES(position_id);
