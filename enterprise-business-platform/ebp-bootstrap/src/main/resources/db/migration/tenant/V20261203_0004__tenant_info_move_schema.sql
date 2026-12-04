-- 租户模块数据迁移到独立 schema（见后端规范 5.2：每模块独立 schema）
-- 原 ebp_platform.tenant_info 保留不动，确认数据迁移完成后由 DBA 按流程下线。

CREATE TABLE IF NOT EXISTS ebp_tenant.tenant_info (
    id                 BIGINT UNSIGNED   NOT NULL COMMENT '雪花主键',
    tenant_id          BIGINT UNSIGNED   NOT NULL COMMENT '租户 ID，0 表示平台',
    tenant_code        VARCHAR(32)       NOT NULL COMMENT '租户编码',
    tenant_name        VARCHAR(128)      NOT NULL COMMENT '租户名称',
    status             SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '状态，见字典 tenant_status',
    contact_name       VARCHAR(64)       NOT NULL DEFAULT '' COMMENT '联系人',
    contact_phone      VARCHAR(32)       NOT NULL DEFAULT '' COMMENT '联系电话',
    attributes         JSON              NULL COMMENT '扩展属性，结构见 attributes_version',
    attributes_version SMALLINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '扩展属性结构版本',
    version            INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted            TINYINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by         BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at         DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by         BIGINT UNSIGNED   NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at         DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                         ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_info_code (tenant_id, tenant_code),
    KEY idx_tenant_info_status (tenant_id, status, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '租户信息表';
