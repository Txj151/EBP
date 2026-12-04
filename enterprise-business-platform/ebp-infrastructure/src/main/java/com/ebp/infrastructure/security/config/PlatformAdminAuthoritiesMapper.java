package com.ebp.infrastructure.security.config;

import com.ebp.kernel.security.PermissionCodes;
import com.ebp.kernel.security.RoleCodes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;

/**
 * 超级管理员权限补全。
 * <p>平台管理员（角色码 {@code platform_admin}）在认证阶段直接获得全部权限码，
 * 因此无需在 {@code iam_role_permission} 中逐条维护，新增权限也自动生效。</p>
 * <p>放在认证阶段而不是表达式阶段，是为了让 {@code hasAuthority} 语义保持一致，
 * 避免出现「同一个权限在过滤器里没有、在注解里通过」的不一致。</p>
 */
public class PlatformAdminAuthoritiesMapper implements GrantedAuthoritiesMapper {

    static final String PLATFORM_ADMIN_AUTHORITY = "ROLE_" + RoleCodes.PLATFORM_ADMIN;

    @Override
    public Collection<? extends GrantedAuthority> mapAuthorities(
            Collection<? extends GrantedAuthority> authorities) {
        boolean platformAdmin = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(PLATFORM_ADMIN_AUTHORITY::equals);
        if (!platformAdmin) {
            return authorities;
        }
        List<GrantedAuthority> merged = new ArrayList<>(authorities);
        for (String code : PermissionCodes.all()) {
            merged.add(new SimpleGrantedAuthority(code));
        }
        return merged;
    }
}
