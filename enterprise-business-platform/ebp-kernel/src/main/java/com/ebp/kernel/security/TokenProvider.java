package com.ebp.kernel.security;

/**
 * 访问令牌签发与解析契约。实现位于基础设施层，领域与接口层只依赖此抽象。
 */
public interface TokenProvider {

    /**
     * 签发访问令牌。
     *
     * @param userId   用户 ID
     * @param tenantId 租户 ID
     * @param username 登录账号
     * @return 令牌字符串
     */
    String issueAccessToken(long userId, long tenantId, String username);

    /**
     * 签发刷新令牌。
     *
     * @param userId   用户 ID
     * @param tenantId 租户 ID
     * @param username 登录账号
     * @return 令牌字符串
     */
    String issueRefreshToken(long userId, long tenantId, String username);

    /**
     * 解析令牌。
     *
     * @param token 令牌字符串
     * @return 解析结果；令牌无效、签名不符或过期时返回 {@code null}
     */
    TokenPayload parse(String token);
}
