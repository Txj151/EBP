package com.ebp.tenant.interfaces.rest;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.api.Result;
import com.ebp.kernel.security.PermissionCodes;
import com.ebp.tenant.application.service.TenantApplicationService;
import com.ebp.tenant.interfaces.dto.CreateTenantDTO;
import com.ebp.tenant.interfaces.dto.TenantStatusDTO;
import com.ebp.tenant.interfaces.dto.UpdateTenantDTO;
import com.ebp.tenant.interfaces.vo.TenantOptionVO;
import com.ebp.tenant.interfaces.vo.TenantVO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantApplicationService tenantApplicationService;

    /**
     * 租户切换器选项，登录即可访问，不要求租户管理权限。
     */
    @GetMapping("/options")
    public Result<List<TenantOptionVO>> options() {
        return Result.success(tenantApplicationService.options());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_LIST + "')")
    public Result<PageResult<TenantVO>> page(@Valid PageQuery query,
                                             @RequestParam(required = false) String keyword) {
        return Result.success(tenantApplicationService.page(query, keyword));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_LIST + "')")
    public Result<TenantVO> detail(@PathVariable Long id) {
        return Result.success(tenantApplicationService.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_CREATE + "')")
    public Result<Long> create(@Valid @RequestBody CreateTenantDTO dto) {
        return Result.success(tenantApplicationService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_UPDATE + "')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateTenantDTO dto) {
        tenantApplicationService.update(id, dto);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_TOGGLE + "')")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody TenantStatusDTO dto) {
        tenantApplicationService.updateStatus(id, dto.getStatus());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.TENANT_DELETE + "')")
    public Result<Void> delete(@PathVariable Long id) {
        tenantApplicationService.delete(id);
        return Result.success();
    }
}
