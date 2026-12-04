package com.ebp.identity.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.identity.domain.model.User;
import com.ebp.identity.domain.repository.UserRepository;
import com.ebp.identity.infrastructure.persistence.entity.IamUserEntity;
import com.ebp.identity.infrastructure.persistence.mapper.IamUserMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final IamUserMapper iamUserMapper;

    @Override
    public Optional<User> findByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return Optional.empty();
        }
        IamUserEntity entity = iamUserMapper.selectOne(new LambdaQueryWrapper<IamUserEntity>()
                .eq(IamUserEntity::getUsername, username)
                .last("LIMIT 1"));
        return Optional.ofNullable(entity).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(iamUserMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public PageResult<User> page(PageQuery query, String keyword) {
        Page<IamUserEntity> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<IamUserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(condition -> condition
                    .like(IamUserEntity::getUsername, keyword)
                    .or()
                    .like(IamUserEntity::getDisplayName, keyword));
        }
        wrapper.orderByDesc(IamUserEntity::getCreatedAt);
        Page<IamUserEntity> result = iamUserMapper.selectPage(page, wrapper);
        List<User> users = result.getRecords().stream().map(this::toDomain).toList();
        return new PageResult<>(users, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public boolean existsByUsername(String username, Long excludeId) {
        LambdaQueryWrapper<IamUserEntity> wrapper = new LambdaQueryWrapper<IamUserEntity>()
                .eq(IamUserEntity::getUsername, username);
        if (excludeId != null) {
            wrapper.ne(IamUserEntity::getId, excludeId);
        }
        return iamUserMapper.exists(wrapper);
    }

    @Override
    public User save(User user) {
        IamUserEntity entity = toEntity(user);
        iamUserMapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public void update(User user) {
        iamUserMapper.updateById(toEntity(user));
    }

    @Override
    public void delete(Long id) {
        iamUserMapper.deleteById(id);
    }

    @Override
    public void updatePassword(Long userId, String passwordHash) {
        iamUserMapper.updatePassword(userId, passwordHash);
    }

    @Override
    public List<String> findPermissionCodes(Long userId) {
        return iamUserMapper.selectPermissionCodes(userId);
    }

    @Override
    public List<String> findRoleCodes(Long userId) {
        return iamUserMapper.selectRoleCodes(userId);
    }

    @Override
    public List<String> findRoleNames(Long userId) {
        return iamUserMapper.selectRoleNames(userId);
    }

    @Override
    public List<Long> findRoleIds(Long userId) {
        return iamUserMapper.selectRoleIds(userId);
    }

    @Override
    public void replaceRoles(Long userId, List<Long> roleIds) {
        iamUserMapper.softDeleteRoles(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        iamUserMapper.insertRoles(userId, roleIds, IdWorker.getId());
    }

    @Override
    public void recordLogin(Long userId) {
        iamUserMapper.updateLastLoginAt(userId);
    }

    private User toDomain(IamUserEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setTenantId(entity.getTenantId());
        user.setUsername(entity.getUsername());
        user.setPasswordHash(entity.getPasswordHash());
        user.setDisplayName(entity.getDisplayName());
        user.setMobile(entity.getMobile());
        user.setEmail(entity.getEmail());
        user.setStatus(entity.getStatus());
        user.setLastLoginAt(entity.getLastLoginAt());
        return user;
    }

    private IamUserEntity toEntity(User user) {
        IamUserEntity entity = new IamUserEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setDisplayName(user.getDisplayName());
        entity.setMobile(user.getMobile());
        entity.setEmail(user.getEmail());
        entity.setStatus(user.getStatus());
        return entity;
    }
}
