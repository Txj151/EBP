package com.ebp.tenant.application.service;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.exception.BusinessException;
import com.ebp.tenant.domain.model.Tenant;
import com.ebp.tenant.domain.repository.TenantRepository;
import com.ebp.tenant.interfaces.dto.CreateTenantDTO;
import com.ebp.tenant.interfaces.dto.UpdateTenantDTO;
import com.ebp.tenant.interfaces.vo.TenantOptionVO;
import com.ebp.tenant.interfaces.vo.TenantVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantApplicationService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_ENABLED = 1;
    private static final int STATUS_DISABLED = 2;
    private static final int STATUS_CANCELLED = 3;

    private final TenantRepository tenantRepository;

    @Transactional(readOnly = true)
    public PageResult<TenantVO> page(PageQuery query, String keyword) {
        PageResult<Tenant> page = tenantRepository.page(query, keyword);
        return new PageResult<>(
                page.list().stream().map(TenantVO::from).toList(),
                page.total(), page.pageNum(), page.pageSize());
    }

    @Transactional(readOnly = true)
    public TenantVO detail(Long id) {
        return tenantRepository.findById(id)
                .map(TenantVO::from)
                .orElseThrow(() -> new BusinessException("租户不存在"));
    }

    /**
     * 租户切换器使用的精简列表，登录即可访问。
     */
    @Transactional(readOnly = true)
    public List<TenantOptionVO> options() {
        return tenantRepository.findAllEnabled().stream()
                .map(tenant -> new TenantOptionVO(String.valueOf(tenant.getId()),
                        tenant.getTenantName()))
                .toList();
    }

    @Transactional
    public Long create(CreateTenantDTO dto) {
        if (tenantRepository.existsByCode(dto.getTenantCode())) {
            throw new BusinessException("租户编码已存在");
        }
        Tenant tenant = new Tenant();
        tenant.setTenantCode(dto.getTenantCode());
        tenant.setTenantName(dto.getTenantName());
        tenant.setContactName(dto.getContactName() == null ? "" : dto.getContactName());
        tenant.setContactPhone(dto.getContactPhone() == null ? "" : dto.getContactPhone());
        tenant.setStatus(STATUS_ENABLED);
        return tenantRepository.save(tenant).getId();
    }

    /**
     * 更新只允许修改名称与联系人，编码与状态各有独立入口，避免误改影响数据归属。
     */
    @Transactional
    public void update(Long id, UpdateTenantDTO dto) {
        Tenant tenant = requireTenant(id);
        tenant.setTenantName(dto.getTenantName());
        tenant.setContactName(dto.getContactName() == null ? "" : dto.getContactName());
        tenant.setContactPhone(dto.getContactPhone() == null ? "" : dto.getContactPhone());
        tenantRepository.update(tenant);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        if (status == null || status < STATUS_PENDING || status > STATUS_CANCELLED) {
            throw new BusinessException("状态值不合法");
        }
        Tenant tenant = requireTenant(id);
        tenant.setStatus(status);
        tenantRepository.update(tenant);
    }

    @Transactional
    public void delete(Long id) {
        requireTenant(id);
        tenantRepository.delete(id);
    }

    private Tenant requireTenant(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new BusinessException("租户不存在"));
    }
}
