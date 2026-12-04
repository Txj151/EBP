package com.ebp.identity.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "iam_user", schema = "ebp_identity")
public class IamUserEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String username;

    private String passwordHash;

    private String displayName;

    private String mobile;

    private String email;

    private Integer status;

    private LocalDateTime lastLoginAt;
}
