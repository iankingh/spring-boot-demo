package com.xkcoding.oauth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * .
 *
 * @author <a href="https://echocow.cn">EchoCow</a>
 * @date 2020-01-06 15:51
 */
public class PasswordEncodeTest {

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void generatedPasswordHashCanBeVerified() {
        String password = "local-demo-password";
        String encoded = passwordEncoder.encode(password);

        assertNotEquals(password, encoded);
        assertTrue(passwordEncoder.matches(password, encoded));
    }
}
