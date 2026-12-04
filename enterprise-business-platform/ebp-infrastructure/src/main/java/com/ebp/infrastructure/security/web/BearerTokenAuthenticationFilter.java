package com.ebp.infrastructure.security.web;

import com.ebp.common.context.TenantContext;
import com.ebp.common.context.UserContext;
import com.ebp.kernel.security.AuthUser;
import com.ebp.kernel.security.AuthenticationQueryService;
import com.ebp.kernel.security.TokenBlacklist;
import com.ebp.kernel.security.TokenPayload;
import com.ebp.kernel.security.TokenProvider;
import com.ebp.kernel.security.TokenType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 解析 Bearer 访问令牌并写入 Spring Security 上下文。
 * <p>每次请求都会校验账号状态并重新加载权限，因此停用账号、调整权限可立即生效。</p>
 * <p>只负责认证：令牌无效时不抛错，交由授权规则决定是否返回 401。</p>
 */
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    private final TokenProvider tokenProvider;
    private final TokenBlacklist tokenBlacklist;
    private final AuthenticationQueryService authenticationQueryService;
    private final GrantedAuthoritiesMapper authoritiesMapper;

    public BearerTokenAuthenticationFilter(TokenProvider tokenProvider,
            TokenBlacklist tokenBlacklist,
            AuthenticationQueryService authenticationQueryService,
            GrantedAuthoritiesMapper authoritiesMapper) {
        this.tokenProvider = tokenProvider;
        this.tokenBlacklist = tokenBlacklist;
        this.authenticationQueryService = authenticationQueryService;
        this.authoritiesMapper = authoritiesMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        TokenPayload payload = resolveTokenPayload(request.getHeader(HttpHeaders.AUTHORIZATION));
        if (payload != null) {
            Optional<AuthUser> authUser = authenticationQueryService
                    .loadForAuthentication(payload.userId());
            if (authUser.isPresent() && authUser.get().enabled()) {
                AuthUser user = authUser.get();
                UserContext.setUserId(user.userId());
                TenantContext.setTenantId(user.tenantId());
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(user.username(), null,
                                authoritiesMapper.mapAuthorities(buildAuthorities(user))));
            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
            UserContext.clear();
        }
    }

    private List<GrantedAuthority> buildAuthorities(AuthUser user) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String roleCode : user.roleCodes()) {
            authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + roleCode));
        }
        for (String permission : user.permissions()) {
            authorities.add(new SimpleGrantedAuthority(permission));
        }
        return authorities;
    }

    private TokenPayload resolveTokenPayload(String authorization) {
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        TokenPayload payload = tokenProvider.parse(
                authorization.substring(BEARER_PREFIX.length()).trim());
        if (payload == null || payload.type() != TokenType.ACCESS) {
            return null;
        }
        if (tokenBlacklist.isRevoked(payload.tenantId(), payload.tokenId())) {
            return null;
        }
        return payload;
    }
}
