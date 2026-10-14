package com.xkcoding.oauth.oauth;

import com.xkcoding.oauth.config.AuthorizationServerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthorizationServerClientTests {

    @Test
    void publicClientRequiresPkceAndDoesNotOfferThePasswordGrant() {
        AuthorizationServerConfig config = new AuthorizationServerConfig();
        RegisteredClientRepository clients = config.registeredClientRepository();
        RegisteredClient client = clients.findByClientId("oauth2");

        assertNotNull(client);
        assertTrue(client.getClientAuthenticationMethods().contains(ClientAuthenticationMethod.NONE));
        assertTrue(client.getAuthorizationGrantTypes().contains(AuthorizationGrantType.AUTHORIZATION_CODE));
        assertTrue(client.getAuthorizationGrantTypes().contains(AuthorizationGrantType.REFRESH_TOKEN));
        assertFalse(client.getAuthorizationGrantTypes().contains(new AuthorizationGrantType("password")));
        assertTrue(client.getClientSettings().isRequireProofKey());
        assertTrue(client.getClientSettings().isRequireAuthorizationConsent());
    }
}
