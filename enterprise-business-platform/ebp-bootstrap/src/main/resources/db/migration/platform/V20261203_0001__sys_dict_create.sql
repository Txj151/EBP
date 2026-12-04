-- 平台公共字典表（不属于任何单一业务模块）
CREATE TABLE IF NOT EXISTS sys_dict_type (
    id          BIGINT UNSIGNED  NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED  NOT NULL COMMENT '租户 ID，0 表示平台',
    dict_code   VARCHAR(64)      NOT NULL COMMENT '字典编码',
    dict_name   VARCHAR(128)     NOT NULL COMMENT '字典名称',
    remark      VARCHAR(255)     NOT NULL DEFAULT '' COMMENT '备注',
    version     INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                 ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_dict_type_code (tenant_id, dict_code)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '字典类型';

CREATE TABLE IF NOT EXISTS sys_dict_item (
    id          BIGINT UNSIGNED  NOT NULL COMMENT '雪花主键',
    tenant_id   BIGINT UNSIGNED  NOT NULL COMMENT '租户 ID，0 表示平台',
    dict_code   VARCHAR(64)      NOT NULL COMMENT '字典编码',
    item_value  VARCHAR(64)      NOT NULL COMMENT '字典值',
    item_label  VARCHAR(128)     NOT NULL COMMENT '字典标签',
    sort_no     INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '排序号',
    version     INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '创建人',
    created_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间(UTC)',
    updated_by  BIGINT UNSIGNED  NOT NULL DEFAULT 0 COMMENT '更新人',
    updated_at  DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                                 ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间(UTC)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_dict_item_value (tenant_id, dict_code, item_value),
    KEY idx_sys_dict_item_code (tenant_id, dict_code, sort_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '字典项';
