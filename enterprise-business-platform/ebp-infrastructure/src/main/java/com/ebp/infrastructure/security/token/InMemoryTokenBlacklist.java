package com.ebp.infrastructure.security.token;

import com.ebp.kernel.security.TokenBlacklist;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * 进程内令牌黑名单。
 * <p>只适用于单实例部署；多实例或需要重启后仍生效时，应替换为 Redis 实现，
 * 接口 {@link TokenBlacklist} 保持不变，业务代码无需修改。</p>
 */
@Component
public class InMemoryTokenBlacklist implements TokenBlacklist {

    private final Map<String, Instant> revoked = new ConcurrentHashMap<>();

    @Override
    public void revoke(long userId, long tenantId, String tokenId, Instant expiresAt) {
        if (tokenId == null || tokenId.isBlank()) {
            return;
        }
        purgeExpired();
        revoked.put(key(tenantId, tokenId), expiresAt == null ? Instant.now() : expiresAt);
    }

    @Override
    public boolean isRevoked(long tenantId, String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return false;
        }
        Instant expiresAt = revoked.get(key(tenantId, tokenId));
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt.isBefore(Instant.now())) {
            revoked.remove(key(tenantId, tokenId));
            return false;
        }
        return true;
    }

    private void purgeExpired() {
        Instant now = Instant.now();
        revoked.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
    }

    private String key(long tenantId, String tokenId) {
        return tenantId + ":" + tokenId;
    }
}
