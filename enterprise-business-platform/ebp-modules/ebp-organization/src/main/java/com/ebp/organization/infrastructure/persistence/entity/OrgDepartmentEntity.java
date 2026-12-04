package com.ebp.organization.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "org_department", schema = "ebp_organization")
public class OrgDepartmentEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long parentId;

    private String deptCode;

    private String deptName;

    private Long leaderId;

    private Integer sortNo;

    private Integer status;

    private String attributes;

    private Integer attributesVersion;
}
