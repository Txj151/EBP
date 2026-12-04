package com.ebp.tenant.domain.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Tenant {

    private Long id;
    private String tenantCode;
    private String tenantName;
    private Integer status;
    private String contactName;
    private String contactPhone;
    private Integer version;
    private LocalDateTime createdAt;
}
