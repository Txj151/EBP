package com.ebp.common.context;

public final class TenantContext {

    public static final long PLATFORM_TENANT_ID = 0L;

    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(long tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static long getTenantId() {
        Long tenantId = CURRENT_TENANT.get();
        return tenantId == null ? PLATFORM_TENANT_ID : tenantId;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
