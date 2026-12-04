package com.ebp.infrastructure.security.password;

import com.ebp.kernel.security.PasswordEncoder;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

/**
 * PBKDF2-HMAC-SHA256 密码编码器。
 * <p>存储格式：{@code pbkdf2$iterations$saltBase64$hashBase64}，盐随哈希一同保存，便于后续轮换算法。</p>
 */
@Component
public class Pbkdf2PasswordEncoder implements PasswordEncoder {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2";
    private static final int DEFAULT_ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final SecureRandom secureRandom = new SecureRandom();
    private final int iterations;

    public Pbkdf2PasswordEncoder() {
        this(DEFAULT_ITERATIONS);
    }

    public Pbkdf2PasswordEncoder(int iterations) {
        this.iterations = iterations;
    }

    @Override
    public String encode(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] hash = derive(rawPassword, salt, iterations);
        Base64.Encoder encoder = Base64.getEncoder();
        return String.join("$", PREFIX, String.valueOf(iterations),
                encoder.encodeToString(salt), encoder.encodeToString(hash));
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        String[] parts = passwordHash.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int storedIterations = Integer.parseInt(parts[1]);
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(parts[2]);
            byte[] expected = decoder.decode(parts[3]);
            byte[] actual = derive(rawPassword, salt, storedIterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private byte[] derive(String rawPassword, byte[] salt, int iterationCount) {
        PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, iterationCount, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("密码派生失败", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
