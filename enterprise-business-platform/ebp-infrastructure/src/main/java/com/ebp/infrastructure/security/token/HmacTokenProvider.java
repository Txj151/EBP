package com.ebp.infrastructure.security.token;

import com.ebp.kernel.security.TokenPayload;
import com.ebp.kernel.security.TokenProvider;
import com.ebp.kernel.security.TokenType;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.StringJoiner;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * HMAC-SHA256 签名的自包含令牌，格式 {@code base64url(payload).base64url(signature)}。
 * <p>payload 字段：userId:tenantId:tokenType:tokenId:expiresAt:username</p>
 * <p>无需会话存储即可校验；登出通过 {@link com.ebp.kernel.security.TokenBlacklist} 撤销。</p>
 */
@Component
public class HmacTokenProvider implements TokenProvider {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String SEPARATOR = ".";
    private static final String FIELD_SEPARATOR = ":";
    private static final int FIELD_COUNT = 6;

    private final byte[] secret;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public HmacTokenProvider(
            @Value("${ebp.security.token-secret}") String tokenSecret,
            @Value("${ebp.security.access-token-ttl-minutes:120}") long accessTtlMinutes,
            @Value("${ebp.security.refresh-token-ttl-minutes:10080}") long refreshTtlMinutes) {
        if (tokenSecret == null || tokenSecret.length() < 32) {
            throw new IllegalStateException("ebp.security.token-secret 至少需要 32 个字符");
        }
        this.secret = tokenSecret.getBytes(StandardCharsets.UTF_8);
        this.accessTtl = Duration.ofMinutes(accessTtlMinutes);
        this.refreshTtl = Duration.ofMinutes(refreshTtlMinutes);
    }

    @Override
    public String issueAccessToken(long userId, long tenantId, String username) {
        return issue(userId, tenantId, username, TokenType.ACCESS, accessTtl);
    }

    @Override
    public String issueRefreshToken(long userId, long tenantId, String username) {
        return issue(userId, tenantId, username, TokenType.REFRESH, refreshTtl);
    }

    @Override
    public TokenPayload parse(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        int index = token.lastIndexOf(SEPARATOR);
        if (index <= 0 || index == token.length() - 1) {
            return null;
        }
        String encodedPayload = token.substring(0, index);
        String signature = token.substring(index + 1);
        if (!MessageDigest.isEqual(sign(encodedPayload).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            String payload = new String(Base64.getUrlDecoder().decode(encodedPayload),
                    StandardCharsets.UTF_8);
            String[] fields = payload.split(FIELD_SEPARATOR);
            if (fields.length != FIELD_COUNT) {
                return null;
            }
            TokenType type = TokenType.fromCode(fields[2]);
            if (type == null) {
                return null;
            }
            Instant expiresAt = Instant.ofEpochSecond(Long.parseLong(fields[4]));
            if (expiresAt.isBefore(Instant.now())) {
                return null;
            }
            return new TokenPayload(Long.parseLong(fields[0]), Long.parseLong(fields[1]),
                    fields[5], type, fields[3], expiresAt);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String issue(long userId, long tenantId, String username, TokenType type,
            Duration ttl) {
        long expiresAt = Instant.now().plus(ttl).getEpochSecond();
        StringJoiner joiner = new StringJoiner(FIELD_SEPARATOR);
        joiner.add(String.valueOf(userId))
                .add(String.valueOf(tenantId))
                .add(type.getCode())
                .add(UUID.randomUUID().toString().replace("-", ""))
                .add(String.valueOf(expiresAt))
                .add(username == null ? "" : username);
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(joiner.toString().getBytes(StandardCharsets.UTF_8));
        return encodedPayload + SEPARATOR + sign(encodedPayload);
    }

    private String sign(String encodedPayload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            byte[] signature = mac.doFinal(encodedPayload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("令牌签名失败", exception);
        }
    }
}
