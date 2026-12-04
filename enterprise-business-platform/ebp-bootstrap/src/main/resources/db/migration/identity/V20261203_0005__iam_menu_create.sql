-- 菜单表：后端下发菜单树的唯一数据来源（方案 A：存前端组件路径）
-- 与权限的关系：菜单自身的 permission_code 即其访问权限，复用 iam_role_permission，不另建角色菜单表。

CREATE TABLE IF NOT EXISTS ebp_identity.iam_menu (
    id              BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id       BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    parent_id       BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '上级菜单 ID，0 为顶级',
    menu_code       VARCHAR(64)       NOT NULL COMMENT '菜单编码，全局稳定标识',
    menu_name       VARCHAR(64)       NOT NULL COMMENT '菜单名称',
    menu_type       SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '类型：1 目录 2 菜单 3 按钮',
    path            VARCHAR(128)      NOT NULL DEFAULT '' COMMENT '路由路径',
    component       VARCHAR(255)      NOT NULL DEFAULT '' COMMENT '前端组件相对路径',
    icon            VARCHAR(64)       NOT NULL DEFAULT '' COMMENT '图标名',
    permission_code VARCHAR(128)      NOT NULL DEFAULT '' COMMENT '访问所需权限码',
    sort_no         INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '排序号',
    visible         TINYINT UNSIGNED  NOT NULL DEFAULT 1 COMMENT '是否在导航中可见',
    keep_alive      TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '是否缓存页面',
    version         INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted         TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by      BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at      DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by      BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at      DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                      ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_iam_menu_code (tenant_id, menu_code),
    KEY idx_iam_menu_parent (tenant_id, parent_id, sort_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '菜单';
