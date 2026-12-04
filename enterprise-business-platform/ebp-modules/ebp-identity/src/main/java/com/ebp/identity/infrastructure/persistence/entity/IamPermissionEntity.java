package com.ebp.identity.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "iam_permission", schema = "ebp_identity")
public class IamPermissionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String permissionCode;

    private String permissionName;

    private Integer resourceType;

    private String parentCode;

    private Integer sortNo;
}
