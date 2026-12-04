package com.ebp.identity.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.identity.domain.model.Role;
import com.ebp.identity.domain.repository.RoleRepository;
import com.ebp.identity.infrastructure.persistence.entity.IamRoleEntity;
import com.ebp.identity.infrastructure.persistence.mapper.IamRoleMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepository {

    private final IamRoleMapper iamRoleMapper;

    @Override
    public PageResult<Role> page(PageQuery query, String keyword) {
        Page<IamRoleEntity> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<IamRoleEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(condition -> condition
                    .like(IamRoleEntity::getRoleName, keyword)
                    .or()
                    .like(IamRoleEntity::getRoleCode, keyword));
        }
        wrapper.orderByDesc(IamRoleEntity::getCreatedAt);
        Page<IamRoleEntity> result = iamRoleMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Optional<Role> findById(Long id) {
        return Optional.ofNullable(iamRoleMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<Role> findAllEnabled() {
        return iamRoleMapper.selectList(new LambdaQueryWrapper<IamRoleEntity>()
                        .eq(IamRoleEntity::getStatus, 1)
                        .orderByAsc(IamRoleEntity::getId))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByCode(String roleCode, Long excludeId) {
        LambdaQueryWrapper<IamRoleEntity> wrapper = new LambdaQueryWrapper<IamRoleEntity>()
                .eq(IamRoleEntity::getRoleCode, roleCode);
        if (excludeId != null) {
            wrapper.ne(IamRoleEntity::getId, excludeId);
        }
        return iamRoleMapper.exists(wrapper);
    }

    @Override
    public Role save(Role role) {
        IamRoleEntity entity = toEntity(role);
        iamRoleMapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public void update(Role role) {
        iamRoleMapper.updateById(toEntity(role));
    }

    @Override
    public void delete(Long id) {
        iamRoleMapper.deleteById(id);
    }

    @Override
    public List<String> findPermissionCodes(Long roleId) {
        return iamRoleMapper.selectPermissionCodes(roleId);
    }

    @Override
    public void replacePermissions(Long roleId, List<String> permissionCodes) {
        iamRoleMapper.softDeletePermissions(roleId);
        if (permissionCodes == null || permissionCodes.isEmpty()) {
            return;
        }
        // 按连续区间分配主键：取一个雪花 ID 作为起点，后续按索引偏移
        long startId = com.baomidou.mybatisplus.core.toolkit.IdWorker.getId();
        iamRoleMapper.insertPermissions(roleId, permissionCodes, startId);
    }

    private Role toDomain(IamRoleEntity entity) {
        Role role = new Role();
        role.setId(entity.getId());
        role.setRoleCode(entity.getRoleCode());
        role.setRoleName(entity.getRoleName());
        role.setDataScope(entity.getDataScope());
        role.setStatus(entity.getStatus());
        role.setRemark(entity.getRemark());
        role.setCreatedAt(entity.getCreatedAt());
        return role;
    }

    private IamRoleEntity toEntity(Role role) {
        IamRoleEntity entity = new IamRoleEntity();
        entity.setId(role.getId());
        entity.setRoleCode(role.getRoleCode());
        entity.setRoleName(role.getRoleName());
        entity.setDataScope(role.getDataScope());
        entity.setStatus(role.getStatus());
        entity.setRemark(role.getRemark());
        return entity;
    }
}
