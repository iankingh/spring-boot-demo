package com.xkcoding.rbac.security.config;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtConfigTest {

    @Test
    void doesNotProvideAnInsecureSigningKeyByDefault() {
        JwtConfig config = new JwtConfig();

        assertThrows(IllegalStateException.class, config::signingKey);
    }

    @Test
    void rejectsKeysThatAreInvalidOrTooShort() {
        JwtConfig config = new JwtConfig();

        config.setKey("not-base64!");
        assertThrows(IllegalStateException.class, config::signingKey);

        config.setKey(Base64.getEncoder().encodeToString("short".getBytes()));
        assertThrows(IllegalStateException.class, config::signingKey);
    }

    @Test
    void acceptsBase64EncodedKeysWithAtLeast256Bits() {
        JwtConfig config = new JwtConfig();
        config.setKey(Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes()));

        assertEquals("HmacSHA256", config.signingKey().getAlgorithm());
    }
}
