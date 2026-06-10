package com.mtgr.pollreactivebackend.usecases.get_costumes.application;

import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.pollreactivebackend.domain.persistence.UserRepository;
import com.mtgr.pollreactivebackend.usecases.get_costumes.rest.GetCostumesResponse;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class GetCostumesService {

    private final UserRepository repository;

    public GetCostumesService(UserRepository repository) {
        this.repository = repository;
    }

    public Mono<List<GetCostumesResponse>> getCostumes(GetCostumesCommand command) {
        String userId = command.userId();

        List<UserRepresentation> users = getUsers();

        return Flux.fromIterable(users)
                .filter(userRepresentation -> !Objects.equals(userRepresentation.getId(), userId))
                .flatMap(userRepresentation ->
                        checkIfUserHasVoted(
                                UserId.fromString(userId),
                                UserId.fromString(userRepresentation.getId())
                        )
                                .map(voted -> new GetCostumesResponse(
                                        userRepresentation.getId(),
                                        userRepresentation.getAttributes() != null
                                                && userRepresentation.getAttributes().get("Alias") != null
                                                ? userRepresentation.getAttributes().get("Alias").getFirst()
                                                : "",
                                        userRepresentation.getUsername(),
                                        voted
                                ))
                )
                .collectSortedList(Comparator.comparing(GetCostumesResponse::alias, String.CASE_INSENSITIVE_ORDER))
                .doOnNext(list -> list.forEach(costume -> log.info(costume.toString())));
    }

    public Mono<Boolean> checkIfUserHasVoted(UserId userId, UserId votedUserId) {
        return repository.findLastVote(userId.uuid(), votedUserId.uuid())
                .map(entity -> true)
                .defaultIfEmpty(false);
    }

    public List<UserRepresentation> getUsers() {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl("http://localhost:30180")
                .realm("poll-app")
                .clientId("poll-backend")
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientSecret("TXcwGgWWFhpP2wvyq42mQ8SIphHLaPBW")
                .build();

        return keycloak.realm("poll-app")
                .users()
                .list();
    }
}
