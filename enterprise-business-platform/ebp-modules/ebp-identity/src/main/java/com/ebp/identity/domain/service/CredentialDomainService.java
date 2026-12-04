package com.ebp.identity.domain.service;

import com.ebp.common.exception.BusinessException;
import com.ebp.identity.domain.model.User;
import com.ebp.identity.domain.repository.UserRepository;
import com.ebp.kernel.security.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 凭据校验领域服务：只关心"账号密码是否正确"，不涉及令牌签发与 HTTP。
 */
@Service
@RequiredArgsConstructor
public class CredentialDomainService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User authenticate(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("AUTH_INVALID_CREDENTIAL", "账号或密码不正确"));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BusinessException("AUTH_INVALID_CREDENTIAL", "账号或密码不正确");
        }
        if (!user.isEnabled()) {
            throw new BusinessException("AUTH_ACCOUNT_DISABLED", "账号已被停用，请联系管理员");
        }
        return user;
    }
}
