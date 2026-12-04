package com.ebp.organization.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "org_position", schema = "ebp_organization")
public class OrgPositionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String positionCode;

    private String positionName;

    private Integer sortNo;

    private Integer status;

    private String remark;
}
