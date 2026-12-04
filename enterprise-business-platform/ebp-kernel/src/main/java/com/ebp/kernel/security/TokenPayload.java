package com.ebp.kernel.security;

import java.time.Instant;

/**
 * 访问令牌中承载的最小身份信息。
 *
 * @param userId    用户 ID
 * @param tenantId  租户 ID
 * @param username  登录账号
 * @param type      令牌类型
 * @param tokenId   令牌唯一标识，用于登出后的黑名单校验
 * @param expiresAt 过期时间
 */
public record TokenPayload(long userId, long tenantId, String username, TokenType type,
                           String tokenId, Instant expiresAt) {
}
