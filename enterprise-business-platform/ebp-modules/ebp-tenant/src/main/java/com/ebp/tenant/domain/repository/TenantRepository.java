package com.ebp.tenant.domain.repository;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.tenant.domain.model.Tenant;
import java.util.List;
import java.util.Optional;

public interface TenantRepository {

    PageResult<Tenant> page(PageQuery query, String keyword);

    Optional<Tenant> findById(Long id);

    boolean existsByCode(String tenantCode);

    List<Tenant> findAllEnabled();

    Tenant save(Tenant tenant);

    void update(Tenant tenant);

    void delete(Long id);
}
