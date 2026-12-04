package com.ebp.identity.domain.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Role {

    private Long id;
    private String roleCode;
    private String roleName;
    private Integer dataScope;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
