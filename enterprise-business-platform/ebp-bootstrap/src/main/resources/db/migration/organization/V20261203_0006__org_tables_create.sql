-- 组织模块：部门、岗位、成员归属
-- 数据所有权：ebp_organization schema，前缀 org_

CREATE TABLE IF NOT EXISTS ebp_organization.org_department (
    id          BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    parent_id   BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '上级部门 ID，0 为顶级',
    dept_code   VARCHAR(64)       NOT NULL COMMENT '部门编码',
    dept_name   VARCHAR(128)      NOT NULL COMMENT '部门名称',
    leader_id   BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '负责人用户 ID',
    sort_no     INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '排序号',
    status      SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态，见字典 org_status',
    attributes         JSON              NULL COMMENT '扩展属性',
    attributes_version SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '扩展属性结构版本',
    version     INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                  ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_org_dept_code (tenant_id, dept_code),
    KEY idx_org_dept_parent (tenant_id, parent_id, sort_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '部门';

CREATE TABLE IF NOT EXISTS ebp_organization.org_position (
    id          BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    position_code VARCHAR(64)     NOT NULL COMMENT '岗位编码',
    position_name VARCHAR(128)    NOT NULL COMMENT '岗位名称',
    sort_no     INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '排序号',
    status      SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态，见字典 org_status',
    remark      VARCHAR(255)      NOT NULL DEFAULT '' COMMENT '备注',
    version     INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                  ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_org_position_code (tenant_id, position_code)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '岗位';

CREATE TABLE IF NOT EXISTS ebp_organization.org_member (
    id          BIGINT UNSIGNED  NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED  NOT NULL COMMENT '租户 ID，0 表示平台',
    user_id     BIGINT UNSIGNED  NOT NULL COMMENT '用户 ID',
    dept_id     BIGINT UNSIGNED  NOT NULL COMMENT '部门 ID',
    position_id BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '岗位 ID，0 表示未分配',
    is_primary  TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否主部门',
    version     INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                 ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_org_member (tenant_id, user_id, dept_id),
    KEY idx_org_member_dept (tenant_id, dept_id),
    KEY idx_org_member_user (tenant_id, user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '部门成员';
