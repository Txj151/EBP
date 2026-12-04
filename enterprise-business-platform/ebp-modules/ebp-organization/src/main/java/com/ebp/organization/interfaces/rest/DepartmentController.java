package com.ebp.organization.interfaces.rest;

import com.ebp.common.api.Result;
import com.ebp.kernel.security.PermissionCodes;
import com.ebp.organization.application.service.DepartmentApplicationService;
import com.ebp.organization.interfaces.dto.DepartmentSaveDTO;
import com.ebp.organization.interfaces.vo.DepartmentVO;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/organization/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentApplicationService departmentApplicationService;

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ORG_DEPARTMENT_LIST + "')")
    public Result<List<DepartmentVO>> tree() {
        return Result.success(departmentApplicationService.tree());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.ORG_DEPARTMENT_CREATE + "')")
    public Result<String> create(@Valid @RequestBody DepartmentSaveDTO dto) {
        return Result.success(departmentApplicationService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ORG_DEPARTMENT_UPDATE + "')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DepartmentSaveDTO dto) {
        departmentApplicationService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.ORG_DEPARTMENT_DELETE + "')")
    public Result<Void> delete(@PathVariable Long id) {
        departmentApplicationService.delete(id);
        return Result.success();
    }
}
