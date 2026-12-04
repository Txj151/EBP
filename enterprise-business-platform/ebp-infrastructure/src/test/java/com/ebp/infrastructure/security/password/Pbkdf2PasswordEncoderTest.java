package com.ebp.infrastructure.security.password;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Pbkdf2PasswordEncoderTest {

    private final Pbkdf2PasswordEncoder encoder = new Pbkdf2PasswordEncoder(1000);

    @Test
    void encodeThenMatchesSucceeds() {
        String hash = encoder.encode("Admin@123");

        assertTrue(encoder.matches("Admin@123", hash));
    }

    @Test
    void wrongPasswordFails() {
        String hash = encoder.encode("Admin@123");

        assertFalse(encoder.matches("admin@123", hash));
    }

    @Test
    void samePasswordProducesDifferentHash() {
        String first = encoder.encode("Admin@123");
        String second = encoder.encode("Admin@123");

        // 每次使用随机盐，哈希必须不同，否则盐失效
        assertNotEquals(first, second);
    }

    @Test
    void malformedHashIsRejected() {
        assertFalse(encoder.matches("Admin@123", "not-a-valid-hash"));
        assertFalse(encoder.matches("Admin@123", null));
        assertFalse(encoder.matches(null, "pbkdf2$1000$c2FsdA==$aGFzaA=="));
    }

    @Test
    void hashCarriesAlgorithmAndIterations() {
        String hash = encoder.encode("secret");

        assertTrue(hash.startsWith("pbkdf2$1000$"));
        // 四段：算法、迭代次数、盐、哈希
        org.junit.jupiter.api.Assertions.assertEquals(4, hash.split("\\$").length);
    }
}
