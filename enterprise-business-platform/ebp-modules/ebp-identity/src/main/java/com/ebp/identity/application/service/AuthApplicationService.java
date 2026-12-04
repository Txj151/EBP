package com.ebp.identity.application.service;

import com.ebp.common.exception.BusinessException;
import com.ebp.identity.domain.model.User;
import com.ebp.identity.domain.repository.UserRepository;
import com.ebp.identity.domain.service.CredentialDomainService;
import com.ebp.identity.interfaces.dto.LoginDTO;
import com.ebp.identity.interfaces.dto.RefreshTokenDTO;
import com.ebp.identity.interfaces.vo.CurrentUserVO;
import com.ebp.identity.interfaces.vo.LoginVO;
import com.ebp.kernel.security.TokenBlacklist;
import com.ebp.kernel.security.TokenPayload;
import com.ebp.kernel.security.TokenProvider;
import com.ebp.kernel.security.TokenType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录会话用例：登录、刷新、登出、当前用户。
 * <p>只负责会话生命周期；凭据校验在 {@link CredentialDomainService}，
 * 用户资料查询在 {@code UserQueryApplicationService}。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final CredentialDomainService credentialDomainService;
    private final UserRepository userRepository;
    private final TokenProvider tokenProvider;
    private final TokenBlacklist tokenBlacklist;

    @Transactional
    public LoginVO login(LoginDTO dto) {
        User user = credentialDomainService.authenticate(dto.getUsername(), dto.getPassword());
        List<String> permissions = userRepository.findPermissionCodes(user.getId());
        List<String> roles = userRepository.findRoleCodes(user.getId());
        userRepository.recordLogin(user.getId());

        String accessToken = tokenProvider.issueAccessToken(
                user.getId(), user.getTenantId(), user.getUsername());
        String refreshToken = tokenProvider.issueRefreshToken(
                user.getId(), user.getTenantId(), user.getUsername());
        return new LoginVO(accessToken, refreshToken, String.valueOf(user.getId()),
                user.getDisplayName(), String.valueOf(user.getTenantId()), permissions, roles);
    }

    @Transactional(readOnly = true)
    public LoginVO refresh(RefreshTokenDTO dto) {
        TokenPayload payload = tokenProvider.parse(dto.getRefreshToken());
        if (payload == null || payload.type() != TokenType.REFRESH) {
            throw new BusinessException("AUTH_INVALID_REFRESH_TOKEN", "刷新令牌无效或已过期");
        }
        // 登出后刷新令牌同样必须失效，否则无法真正结束会话
        if (tokenBlacklist.isRevoked(payload.tenantId(), payload.tokenId())) {
            throw new BusinessException("AUTH_INVALID_REFRESH_TOKEN", "刷新令牌已被撤销");
        }

        String accessToken = tokenProvider.issueAccessToken(
                payload.userId(), payload.tenantId(), payload.username());
        User user = userRepository.findById(payload.userId())
                .orElseThrow(() -> new BusinessException("AUTH_INVALID_REFRESH_TOKEN", "账号不存在"));
        return new LoginVO(accessToken, null, String.valueOf(user.getId()), user.getDisplayName(),
                String.valueOf(user.getTenantId()),
                userRepository.findPermissionCodes(user.getId()),
                userRepository.findRoleCodes(user.getId()));
    }

    @Transactional(readOnly = true)
    public void logout(String accessToken, String rawRefreshToken) {
        revokeIfPresent(accessToken, TokenType.ACCESS);
        revokeIfPresent(rawRefreshToken, TokenType.REFRESH);
    }

    @Transactional(readOnly = true)
    public CurrentUserVO currentUser(long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return new CurrentUserVO(String.valueOf(user.getId()), user.getUsername(),
                user.getDisplayName(), String.valueOf(user.getTenantId()),
                userRepository.findPermissionCodes(userId), userRepository.findRoleCodes(userId));
    }

    private void revokeIfPresent(String token, TokenType expectedType) {
        if (token == null || token.isBlank()) {
            return;
        }
        TokenPayload payload = tokenProvider.parse(token);
        if (payload != null && payload.type() == expectedType) {
            tokenBlacklist.revoke(payload.userId(), payload.tenantId(), payload.tokenId(),
                    payload.expiresAt());
        }
    }
}
