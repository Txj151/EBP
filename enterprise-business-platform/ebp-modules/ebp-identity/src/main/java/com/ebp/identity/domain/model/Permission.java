package com.ebp.identity.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Permission {

    private Long id;
    private String permissionCode;
    private String permissionName;
    private Integer resourceType;
    private String parentCode;
    private Integer sortNo;
}
