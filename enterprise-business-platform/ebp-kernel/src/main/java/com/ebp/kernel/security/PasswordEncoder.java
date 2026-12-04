package com.ebp.kernel.security;

/**
 * 密码哈希契约。实现负责加盐派生与恒定时间比较。
 */
public interface PasswordEncoder {

    /**
     * 生成密码哈希。
     *
     * @param rawPassword 明文密码
     * @return 可存储的哈希串，需携带算法与盐信息
     */
    String encode(String rawPassword);

    /**
     * 校验密码。
     *
     * @param rawPassword   明文密码
     * @param passwordHash  已存储的哈希串
     * @return 是否匹配
     */
    boolean matches(String rawPassword, String passwordHash);
}
