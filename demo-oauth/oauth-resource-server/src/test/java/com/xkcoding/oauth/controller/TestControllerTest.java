package com.xkcoding.oauth.controller;

import com.xkcoding.oauth.config.ResourceServerSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TestController.class)
@Import(ResourceServerSecurityConfig.class)
class TestControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/read")).andExpect(status().isUnauthorized());
    }

    @Test
    void enforcesRoleBasedAccess() throws Exception {
        mockMvc.perform(get("/admin").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
            .andExpect(status().isOk())
            .andExpect(content().string("ADMIN"));
        mockMvc.perform(get("/test").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void enforcesScopeBasedAccess() throws Exception {
        mockMvc.perform(get("/read").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_READ"))))
            .andExpect(status().isOk())
            .andExpect(content().string("READ"));
        mockMvc.perform(get("/write").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_READ"))))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/write").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_WRITE"))))
            .andExpect(status().isOk())
            .andExpect(content().string("WRITE"));
    }
}
