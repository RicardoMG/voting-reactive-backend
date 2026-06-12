package com.mtgr.votingreactivebackend.infraestructure.keycloak;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KeycloakClient {

    public List<UserRepresentation> getUsers() {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl("http://localhost:30180")
                .realm("voting-app")
                .clientId("voting-backend")
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientSecret("Gyv6p7NWRrOWzRib1AGi31uLv4uRAV0c")
                .build();

        return keycloak.realm("voting-app")
                .users()
                .list();
    }
}
