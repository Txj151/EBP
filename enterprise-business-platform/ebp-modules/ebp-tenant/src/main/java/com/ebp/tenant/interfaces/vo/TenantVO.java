package com.ebp.tenant.interfaces.vo;

import com.ebp.tenant.domain.model.Tenant;

public record TenantVO(String id, String tenantCode, String tenantName, Integer status,
                       String contactName, String contactPhone, String createdAt) {

    public static TenantVO from(Tenant tenant) {
        return new TenantVO(
                tenant.getId() == null ? null : String.valueOf(tenant.getId()),
                tenant.getTenantCode(),
                tenant.getTenantName(),
                tenant.getStatus(),
                tenant.getContactName(),
                tenant.getContactPhone(),
                tenant.getCreatedAt() == null ? null : tenant.getCreatedAt().toString());
    }
}
