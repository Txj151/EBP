package com.ebp.tenant.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "tenant_info", schema = "ebp_tenant")
public class TenantEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantCode;

    private String tenantName;

    private Integer status;

    private String contactName;

    private String contactPhone;

    private String attributes;

    private Integer attributesVersion;
}
