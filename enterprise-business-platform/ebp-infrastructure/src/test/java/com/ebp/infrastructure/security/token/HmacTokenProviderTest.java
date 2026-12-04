package com.ebp.infrastructure.security.token;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ebp.kernel.security.TokenPayload;
import com.ebp.kernel.security.TokenType;
import org.junit.jupiter.api.Test;

class HmacTokenProviderTest {

    private static final String SECRET = "test-secret-key-at-least-32-chars-long";

    @Test
    void issuedAccessTokenRoundTrips() {
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 120, 10080);

        String token = provider.issueAccessToken(1001L, 0L, "admin");
        TokenPayload payload = provider.parse(token);

        assertNotNull(payload);
        assertEquals(1001L, payload.userId());
        assertEquals(0L, payload.tenantId());
        assertEquals("admin", payload.username());
        assertEquals(TokenType.ACCESS, payload.type());
    }

    @Test
    void refreshTokenHasDistinctType() {
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 120, 10080);

        TokenPayload payload = provider.parse(provider.issueRefreshToken(1L, 0L, "u"));

        assertNotNull(payload);
        assertEquals(TokenType.REFRESH, payload.type());
    }

    @Test
    void tamperedTokenIsRejected() {
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 120, 10080);
        String token = provider.issueAccessToken(1L, 0L, "admin");

        // 篡改签名最后一个字符
        char last = token.charAt(token.length() - 1);
        char replacement = last == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, token.length() - 1) + replacement;

        assertNull(provider.parse(tampered));
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        HmacTokenProvider issuer = new HmacTokenProvider(SECRET, 120, 10080);
        HmacTokenProvider verifier = new HmacTokenProvider(
                "another-secret-key-at-least-32-chars", 120, 10080);

        assertNull(verifier.parse(issuer.issueAccessToken(1L, 0L, "admin")));
    }

    @Test
    void expiredTokenIsRejected() {
        // TTL 为 0 分钟，签发即过期
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 0, 0);

        assertNull(provider.parse(provider.issueAccessToken(1L, 0L, "admin")));
    }

    @Test
    void malformedInputReturnsNull() {
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 120, 10080);

        assertNull(provider.parse(null));
        assertNull(provider.parse(""));
        assertNull(provider.parse("no-separator"));
        assertNull(provider.parse("payload."));
    }

    @Test
    void shortSecretIsRejected() {
        assertThrows(IllegalStateException.class,
                () -> new HmacTokenProvider("too-short", 120, 10080));
    }

    @Test
    void issuedTokensHaveUniqueIds() {
        HmacTokenProvider provider = new HmacTokenProvider(SECRET, 120, 10080);

        TokenPayload first = provider.parse(provider.issueAccessToken(1L, 0L, "a"));
        TokenPayload second = provider.parse(provider.issueAccessToken(1L, 0L, "a"));

        assertNotNull(first);
        assertNotNull(second);
        // 令牌 ID 唯一，黑名单才能精确撤销单个令牌
        org.junit.jupiter.api.Assertions.assertNotEquals(first.tokenId(), second.tokenId());
    }
}
