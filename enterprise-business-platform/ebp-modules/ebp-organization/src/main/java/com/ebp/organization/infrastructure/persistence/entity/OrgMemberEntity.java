package com.ebp.organization.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "org_member", schema = "ebp_organization")
public class OrgMemberEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long deptId;

    private Long positionId;

    private Integer isPrimary;
}
