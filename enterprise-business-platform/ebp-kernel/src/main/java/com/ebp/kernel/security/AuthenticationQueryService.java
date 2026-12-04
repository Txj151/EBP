package com.ebp.kernel.security;

import java.util.Optional;

/**
 * 鉴权信息查询契约。
 * <p>由身份模块实现，基础设施层在每次请求时调用，用于校验账号状态并加载权限。</p>
 * <p>不提供缓存：账号停用、权限变更必须立即生效。</p>
 */
public interface AuthenticationQueryService {

    /**
     * 按用户 ID 加载鉴权信息。
     *
     * @param userId 用户 ID
     * @return 用户不存在或已删除时返回 {@link Optional#empty()}
     */
    Optional<AuthUser> loadForAuthentication(long userId);
}
