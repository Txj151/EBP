-- 身份认证：用户、角色、权限（阶段 2 完整实现，阶段 1 先支撑登录闭环）
-- 注意：表位于 ebp_identity schema，与 ebp_platform 分离，符合 5.2 数据所有权

CREATE TABLE IF NOT EXISTS ebp_identity.iam_user (
    id             BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id      BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    username       VARCHAR(64)       NOT NULL COMMENT '登录账号',
    password_hash  VARCHAR(255)      NOT NULL COMMENT '密码哈希，pbkdf2$iter$salt$hash',
    display_name   VARCHAR(64)       NOT NULL DEFAULT '' COMMENT '显示名称',
    mobile         VARCHAR(32)       NOT NULL DEFAULT '' COMMENT '手机号（加密存储）',
    email          VARCHAR(128)      NOT NULL DEFAULT '' COMMENT '邮箱（加密存储）',
    status         SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态，见字典 iam_user_status',
    last_login_at  DATETIME(3)       NULL COMMENT '最后登录时间(UTC)',
    attributes         JSON              NULL COMMENT '扩展属性，结构见 attributes_version',
    attributes_version SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '扩展属性结构版本',
    version        INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted        TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by     BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at     DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by     BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at     DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                      ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_user_username (tenant_id, username),
    KEY idx_iam_user_status (tenant_id, status, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '用户账号';

CREATE TABLE IF NOT EXISTS ebp_identity.iam_role (
    id          BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    role_code   VARCHAR(64)       NOT NULL COMMENT '角色编码',
    role_name   VARCHAR(128)      NOT NULL COMMENT '角色名称',
    data_scope  SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '数据范围，见字典 iam_data_scope',
    status      SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态，见字典 iam_role_status',
    remark      VARCHAR(255)      NOT NULL DEFAULT '' COMMENT '备注',
    version     INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                  ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_role_code (tenant_id, role_code)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '角色';

CREATE TABLE IF NOT EXISTS ebp_identity.iam_permission (
    id              BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id       BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    permission_code VARCHAR(128)      NOT NULL COMMENT '权限编码，如 txn:order:create',
    permission_name VARCHAR(128)      NOT NULL COMMENT '权限名称',
    resource_type   SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '资源类型：1 菜单 2 按钮 3 接口',
    parent_code     VARCHAR(128)      NOT NULL DEFAULT '' COMMENT '上级权限编码',
    sort_no         INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '排序号',
    version         INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted         TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by      BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at      DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by      BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at      DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                      ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_permission_code (tenant_id, permission_code),
    KEY idx_iam_permission_parent (tenant_id, parent_code, sort_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '权限定义';

CREATE TABLE IF NOT EXISTS ebp_identity.iam_user_role (
    id         BIGINT UNSIGNED  NOT NULL COMMENT '雪花主键',
    tenant_id  BIGINT UNSIGNED  NOT NULL COMMENT '租户 ID，0 表示平台',
    user_id    BIGINT UNSIGNED  NOT NULL COMMENT '用户 ID',
    role_id    BIGINT UNSIGNED  NOT NULL COMMENT '角色 ID',
    version    INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted    TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                 ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_user_role (tenant_id, user_id, role_id),
    KEY idx_iam_user_role_role (tenant_id, role_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '用户角色关系';

CREATE TABLE IF NOT EXISTS ebp_identity.iam_role_permission (
    id              BIGINT UNSIGNED  NOT NULL COMMENT '雪花主键',
    tenant_id       BIGINT UNSIGNED  NOT NULL COMMENT '租户 ID，0 表示平台',
    role_id         BIGINT UNSIGNED  NOT NULL COMMENT '角色 ID',
    permission_code VARCHAR(128)     NOT NULL COMMENT '权限编码',
    version         INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted         TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by      BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at      DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by      BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at      DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                     ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_role_permission (tenant_id, role_id, permission_code),
    KEY idx_iam_role_permission_code (tenant_id, permission_code)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '角色权限关系';
