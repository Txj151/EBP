package com.ebp.identity.infrastructure.security;

import com.ebp.identity.infrastructure.persistence.entity.IamUserEntity;
import com.ebp.identity.infrastructure.persistence.mapper.IamUserMapper;
import com.ebp.kernel.security.AuthUser;
import com.ebp.kernel.security.AuthenticationQueryService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 鉴权信息查询实现。
 * <p>每次请求都会执行：校验账号存在且启用，并加载角色与权限。
 * 不做缓存，保证停用账号、调整权限立即生效。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthenticationQueryServiceImpl implements AuthenticationQueryService {

    private static final int STATUS_ENABLED = 1;

    private final IamUserMapper iamUserMapper;

    @Override
    public Optional<AuthUser> loadForAuthentication(long userId) {
        IamUserEntity entity = iamUserMapper.selectById(userId);
        if (entity == null) {
            return Optional.empty();
        }
        List<String> roleCodes = iamUserMapper.selectRoleCodes(userId);
        List<String> permissions = iamUserMapper.selectPermissionCodes(userId);
        boolean enabled = entity.getStatus() != null && entity.getStatus() == STATUS_ENABLED;
        return Optional.of(new AuthUser(entity.getId(), entity.getTenantId(),
                entity.getUsername(), enabled, roleCodes, permissions));
    }
}
