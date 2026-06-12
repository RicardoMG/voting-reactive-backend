package com.mtgr.votingreactivebackend.infraestructure.keycloak;

import com.mtgr.votingreactivebackend.config.KeycloakProperties;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KeycloakClient {

    private final KeycloakProperties keycloakProperties;

    public KeycloakClient(KeycloakProperties keycloakProperties) {
        this.keycloakProperties = keycloakProperties;
    }

    public List<UserRepresentation> getUsers() {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(keycloakProperties.getServerUrl())
                .realm(keycloakProperties.getRealm())
                .clientId(keycloakProperties.getClientId())
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientSecret(keycloakProperties.getClientSecret())
                .build();

        return keycloak.realm(keycloakProperties.getRealm())
                .users()
                .list();
    }
}
