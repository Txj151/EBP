package com.ebp.tenant.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.tenant.domain.model.Tenant;
import com.ebp.tenant.domain.repository.TenantRepository;
import com.ebp.tenant.infrastructure.persistence.entity.TenantEntity;
import com.ebp.tenant.infrastructure.persistence.mapper.TenantMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class TenantRepositoryImpl implements TenantRepository {

    private final TenantMapper tenantMapper;

    @Override
    public PageResult<Tenant> page(PageQuery query, String keyword) {
        Page<TenantEntity> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<TenantEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(condition -> condition
                    .like(TenantEntity::getTenantName, keyword)
                    .or()
                    .like(TenantEntity::getTenantCode, keyword));
        }
        wrapper.orderByDesc(TenantEntity::getCreatedAt);
        Page<TenantEntity> result = tenantMapper.selectPage(page, wrapper);
        return new PageResult<>(
                result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Optional<Tenant> findById(Long id) {
        return Optional.ofNullable(tenantMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public boolean existsByCode(String tenantCode) {
        return tenantMapper.exists(new LambdaQueryWrapper<TenantEntity>()
                .eq(TenantEntity::getTenantCode, tenantCode));
    }

    @Override
    public List<Tenant> findAllEnabled() {
        return tenantMapper.selectList(new LambdaQueryWrapper<TenantEntity>()
                        .eq(TenantEntity::getStatus, 1)
                        .orderByAsc(TenantEntity::getTenantName))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Tenant save(Tenant tenant) {
        TenantEntity entity = toEntity(tenant);
        tenantMapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public void update(Tenant tenant) {
        tenantMapper.updateById(toEntity(tenant));
    }

    @Override
    public void delete(Long id) {
        tenantMapper.deleteById(id);
    }

    private Tenant toDomain(TenantEntity entity) {
        Tenant tenant = new Tenant();
        tenant.setId(entity.getId());
        tenant.setTenantCode(entity.getTenantCode());
        tenant.setTenantName(entity.getTenantName());
        tenant.setStatus(entity.getStatus());
        tenant.setContactName(entity.getContactName());
        tenant.setContactPhone(entity.getContactPhone());
        tenant.setVersion(entity.getVersion());
        tenant.setCreatedAt(entity.getCreatedAt());
        return tenant;
    }

    private TenantEntity toEntity(Tenant tenant) {
        TenantEntity entity = new TenantEntity();
        entity.setId(tenant.getId());
        entity.setTenantCode(tenant.getTenantCode());
        entity.setTenantName(tenant.getTenantName());
        entity.setStatus(tenant.getStatus());
        entity.setContactName(tenant.getContactName());
        entity.setContactPhone(tenant.getContactPhone());
        entity.setVersion(tenant.getVersion());
        return entity;
    }
}
