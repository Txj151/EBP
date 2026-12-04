package com.ebp.identity.interfaces.rest;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.api.Result;
import com.ebp.identity.application.service.RoleApplicationService;
import com.ebp.identity.interfaces.dto.RolePermissionDTO;
import com.ebp.identity.interfaces.dto.RoleSaveDTO;
import com.ebp.identity.interfaces.vo.RoleVO;
import com.ebp.kernel.security.PermissionCodes;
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
@RequestMapping("/api/identity/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleApplicationService roleApplicationService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_LIST + "')")
    public Result<PageResult<RoleVO>> page(@Valid PageQuery query,
                                           @RequestParam(required = false) String keyword) {
        return Result.success(roleApplicationService.page(query, keyword));
    }

    @GetMapping("/options")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_ASSIGN_ROLE + "')")
    public Result<List<RoleVO>> options() {
        return Result.success(roleApplicationService.enabledOptions());
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_LIST + "')")
    public Result<List<String>> permissions(@PathVariable Long id) {
        return Result.success(roleApplicationService.permissionCodes(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_CREATE + "')")
    public Result<Long> create(@Valid @RequestBody RoleSaveDTO dto) {
        return Result.success(roleApplicationService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_UPDATE + "')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveDTO dto) {
        roleApplicationService.update(id, dto);
        return Result.success();
    }

    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_ASSIGN_PERMISSION + "')")
    public Result<Void> replacePermissions(@PathVariable Long id,
                                           @Valid @RequestBody RolePermissionDTO dto) {
        roleApplicationService.replacePermissions(id, dto.getPermissionCodes());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ROLE_DELETE + "')")
    public Result<Void> delete(@PathVariable Long id) {
        roleApplicationService.delete(id);
        return Result.success();
    }
}
