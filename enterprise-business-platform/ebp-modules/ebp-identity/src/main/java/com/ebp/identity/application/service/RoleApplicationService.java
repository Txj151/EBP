package com.ebp.identity.application.service;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.exception.BusinessException;
import com.ebp.identity.domain.model.Role;
import com.ebp.identity.domain.repository.RoleRepository;
import com.ebp.identity.interfaces.dto.RoleSaveDTO;
import com.ebp.identity.interfaces.vo.RoleVO;
import com.ebp.kernel.security.RoleCodes;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleApplicationService {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public PageResult<RoleVO> page(PageQuery query, String keyword) {
        PageResult<Role> page = roleRepository.page(query, keyword);
        return new PageResult<>(page.list().stream().map(RoleVO::from).toList(),
                page.total(), page.pageNum(), page.pageSize());
    }

    @Transactional(readOnly = true)
    public List<RoleVO> enabledOptions() {
        return roleRepository.findAllEnabled().stream().map(RoleVO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<String> permissionCodes(Long roleId) {
        requireRole(roleId);
        return roleRepository.findPermissionCodes(roleId);
    }

    @Transactional
    public Long create(RoleSaveDTO dto) {
        if (roleRepository.existsByCode(dto.getRoleCode(), null)) {
            throw new BusinessException("角色编码已存在");
        }
        Role role = new Role();
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        role.setDataScope(dto.getDataScope());
        role.setStatus(dto.getStatus());
        role.setRemark(dto.getRemark() == null ? "" : dto.getRemark());
        return roleRepository.save(role).getId();
    }

    @Transactional
    public void update(Long id, RoleSaveDTO dto) {
        Role existing = requireRole(id);
        if (isBuiltinRole(existing.getRoleCode())) {
            throw new BusinessException("内置角色不允许修改编码");
        }
        if (roleRepository.existsByCode(dto.getRoleCode(), id)) {
            throw new BusinessException("角色编码已存在");
        }
        existing.setRoleCode(dto.getRoleCode());
        existing.setRoleName(dto.getRoleName());
        existing.setDataScope(dto.getDataScope());
        existing.setStatus(dto.getStatus());
        existing.setRemark(dto.getRemark() == null ? "" : dto.getRemark());
        roleRepository.update(existing);
    }

    @Transactional
    public void delete(Long id) {
        Role role = requireRole(id);
        if (isBuiltinRole(role.getRoleCode())) {
            throw new BusinessException("内置角色不允许删除");
        }
        roleRepository.delete(id);
    }

    @Transactional
    public void replacePermissions(Long roleId, List<String> permissionCodes) {
        requireRole(roleId);
        roleRepository.replacePermissions(roleId, permissionCodes);
    }

    private Role requireRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
    }

    private boolean isBuiltinRole(String roleCode) {
        return RoleCodes.PLATFORM_ADMIN.equals(roleCode)
                || RoleCodes.TENANT_ADMIN.equals(roleCode)
                || RoleCodes.VIEWER.equals(roleCode);
    }
}
