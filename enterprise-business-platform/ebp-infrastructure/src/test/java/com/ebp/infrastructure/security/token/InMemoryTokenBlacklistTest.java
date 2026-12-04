package com.ebp.infrastructure.security.token;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;

class InMemoryTokenBlacklistTest {

    private final InMemoryTokenBlacklist blacklist = new InMemoryTokenBlacklist();

    @Test
    void revokedTokenIsReported() {
        blacklist.revoke(1L, 0L, "token-1", Instant.now().plus(1, ChronoUnit.HOURS));

        assertTrue(blacklist.isRevoked(0L, "token-1"));
    }

    @Test
    void unknownTokenIsNotRevoked() {
        assertFalse(blacklist.isRevoked(0L, "unknown"));
    }

    @Test
    void revocationIsScopedByTenant() {
        blacklist.revoke(1L, 1L, "token-1", Instant.now().plus(1, ChronoUnit.HOURS));

        // 同一 tokenId 在另一租户下不应被视为已撤销
        assertTrue(blacklist.isRevoked(1L, "token-1"));
        assertFalse(blacklist.isRevoked(2L, "token-1"));
    }

    @Test
    void expiredRevocationIsDropped() {
        // 过期时间为过去，读取时应清理并返回未撤销
        blacklist.revoke(1L, 0L, "expired", Instant.now().minus(1, ChronoUnit.SECONDS));

        assertFalse(blacklist.isRevoked(0L, "expired"));
    }

    @Test
    void blankTokenIdIsIgnored() {
        blacklist.revoke(1L, 0L, "", Instant.now().plus(1, ChronoUnit.HOURS));

        assertFalse(blacklist.isRevoked(0L, ""));
        assertFalse(blacklist.isRevoked(0L, null));
    }
}
