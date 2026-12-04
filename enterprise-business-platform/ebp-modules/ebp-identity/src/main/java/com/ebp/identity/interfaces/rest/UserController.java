package com.ebp.identity.interfaces.rest;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.api.Result;
import com.ebp.identity.application.service.UserApplicationService;
import com.ebp.identity.interfaces.dto.ResetPasswordDTO;
import com.ebp.identity.interfaces.dto.UserSaveDTO;
import com.ebp.identity.interfaces.dto.UserStatusDTO;
import com.ebp.identity.interfaces.vo.UserVO;
import com.ebp.kernel.security.PermissionCodes;
import jakarta.validation.Valid;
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
@RequestMapping("/api/identity/users")
@RequiredArgsConstructor
public class UserController {

    private final UserApplicationService userApplicationService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_LIST + "')")
    public Result<PageResult<UserVO>> page(@Valid PageQuery query,
                                           @RequestParam(required = false) String keyword) {
        return Result.success(userApplicationService.page(query, keyword));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_LIST + "')")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userApplicationService.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_CREATE + "')")
    public Result<Long> create(@Valid @RequestBody UserSaveDTO dto) {
        return Result.success(userApplicationService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_UPDATE + "')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveDTO dto) {
        userApplicationService.update(id, dto);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_UPDATE + "')")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusDTO dto) {
        userApplicationService.updateStatus(id, dto.getStatus());
        return Result.success();
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_RESET_PASSWORD + "')")
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @Valid @RequestBody ResetPasswordDTO dto) {
        userApplicationService.resetPassword(id, dto);
        return Result.success();
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_ASSIGN_ROLE + "')")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody UserSaveDTO dto) {
        userApplicationService.assignRoles(id, dto.getRoleIds());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.USER_DELETE + "')")
    public Result<Void> delete(@PathVariable Long id) {
        userApplicationService.delete(id);
        return Result.success();
    }
}
