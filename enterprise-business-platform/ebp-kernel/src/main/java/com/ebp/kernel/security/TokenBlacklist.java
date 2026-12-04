package com.ebp.kernel.security;

/**
 * 令牌黑名单契约。
 * <p>令牌为自包含结构，登出后无法主动失效，需通过黑名单拒绝剩余有效期内的令牌。</p>
 */
public interface TokenBlacklist {

    /**
     * 将令牌加入黑名单。
     *
     * @param userId   用户 ID
     * @param tenantId 租户 ID
     * @param tokenId  令牌唯一标识
     * @param expiresAt 令牌原始过期时间，用于后续清理
     */
    void revoke(long userId, long tenantId, String tokenId, java.time.Instant expiresAt);

    /**
     * 判断令牌是否已被撤销。
     *
     * @param tenantId 租户 ID
     * @param tokenId  令牌唯一标识
     * @return 是否在黑名单中
     */
    boolean isRevoked(long tenantId, String tokenId);
}
