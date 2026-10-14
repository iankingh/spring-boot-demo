package com.xkcoding.rbac.security.config;

import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;

/**
 * <p>
 * JWT 配置
 * </p>
 *
 * @author yangkai.shen
 * @date Created in 2018-12-07 13:42
 */
@ConfigurationProperties(prefix = "jwt.config")
@Data
public class JwtConfig {
    /**
     * Base64-encoded, at least 256-bit JWT HMAC key supplied by the environment.
     */
    private String key;

    public SecretKey signingKey() {
        if (StrUtil.isBlank(key)) {
            throw new IllegalStateException("A Base64-encoded JWT signing key must be configured");
        }
        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(key));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("The JWT signing key must be valid Base64 and at least 256 bits", exception);
        }
    }

    /**
     * jwt 过期时间，默认值：600000 {@code 10 分钟}.
     */
    private Long ttl = 600000L;

    /**
     * 开启 记住我 之后 jwt 过期时间，默认值 604800000 {@code 7 天}
     */
    private Long remember = 604800000L;
}
