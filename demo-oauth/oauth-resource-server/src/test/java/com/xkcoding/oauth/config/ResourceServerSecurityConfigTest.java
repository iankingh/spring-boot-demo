package com.xkcoding.oauth.config;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceServerSecurityConfigTest {
    @Test
    void convertsScopeAndRoleClaimsIntoAuthorities() {
        Instant now = Instant.now();
        Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .subject("admin")
            .claim("scope", "READ WRITE")
            .claim("authorities", List.of("ROLE_ADMIN"))
            .issuedAt(now)
            .expiresAt(now.plusSeconds(60))
            .build();

        AbstractAuthenticationToken authentication =
            new ResourceServerSecurityConfig().jwtAuthenticationConverter().convert(jwt);

        assertTrue(authentication.getAuthorities().contains(new SimpleGrantedAuthority("SCOPE_READ")));
        assertTrue(authentication.getAuthorities().contains(new SimpleGrantedAuthority("SCOPE_WRITE")));
        assertTrue(authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }
}
