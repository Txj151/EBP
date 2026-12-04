package com.ebp.identity.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "iam_menu", schema = "ebp_identity")
public class IamMenuEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long parentId;

    private String menuCode;

    private String menuName;

    private Integer menuType;

    private String path;

    private String component;

    private String icon;

    private String permissionCode;

    private Integer sortNo;

    private Integer visible;

    private Integer keepAlive;
}
