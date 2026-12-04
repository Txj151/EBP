package com.ebp.identity.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "iam_role", schema = "ebp_identity")
public class IamRoleEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String roleCode;

    private String roleName;

    private Integer dataScope;

    private Integer status;

    private String remark;
}
