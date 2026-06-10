package com.mtgr.votingreactivebackend.usecases.get_results.application;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.infraestructure.keycloak.KeycloakClient;
import com.mtgr.votingreactivebackend.usecases.get_costumes.domain.persistence.GetCostumesRepository;
import com.mtgr.votingreactivebackend.usecases.get_results.domain.persistence.GetResultsRepository;
import com.mtgr.votingreactivebackend.usecases.get_results.infraestructure.persistence.CategoryAveragesProjection;
import com.mtgr.votingreactivebackend.usecases.get_results.infraestructure.rest.GetResultsResponse;
import lombok.Builder;
import lombok.With;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class GetResultsService {

    private final GetResultsRepository repository;

    private final KeycloakClient keycloakClient;

    public GetResultsService(GetResultsRepository repository, GetCostumesRepository getCostumesRepository, KeycloakClient keycloakClient) {
        this.repository = repository;
        this.keycloakClient = keycloakClient;
    }

    public Mono<GetResultsResponse.Root> getResults(GetResultsCommand command) {
        return buildAggregator(command)
                .flatMap(this::fetchDatabaseData)
                .flatMap(this::buildResponse);
    }

    private Mono<GetResultsServiceAggregator> buildAggregator(GetResultsCommand command) {
        return Mono.just(GetResultsServiceAggregator.builder().build());
    }

    private Mono<GetResultsServiceAggregator> fetchDatabaseData(GetResultsServiceAggregator aggregator) {
        // Obtenemos las medias de la BD de forma reactiva y las acumulamos en una lista
        return repository.findCategoryAveragesByLatestVotes()
                .doOnNext(projection -> log.info("Categoría procesada: {}", projection))
                .collectList()
                .map(aggregator::withAverages);
    }

    private Mono<GetResultsResponse.Root> buildResponse(GetResultsServiceAggregator aggregator) {
        // 1. Obtenemos la lista de usuarios de Keycloak
        List<UserRepresentation> users = keycloakClient.getUsers();

        // 2. Procesamos los usuarios de forma reactiva para resolver las consultas a la BD
        return Flux.fromIterable(users)
                .flatMap(userRepresentation -> {
                    UserId userId = UserId.fromString(userRepresentation.getId());

                    // Llamamos al método reactivo que verifica el voto
                    return checkIfUserHasVoted(userId)
                            .map(voted -> {

                                // Extraemos el alias de forma segura
                                String alias = "";
                                if (userRepresentation.getAttributes() != null
                                        && userRepresentation.getAttributes().get("Alias") != null) {
                                    alias = userRepresentation.getAttributes().get("Alias").getFirst();
                                }

                                log.info("## user username: " + userRepresentation.getUsername() +
                                        " alias: " + alias + " voted: " + voted);

                                // Construimos y retornamos el participante individual
                                return new GetResultsResponse.Participant(
                                        userRepresentation.getId(),
                                        alias,
                                        userRepresentation.getUsername(),
                                        voted
                                );
                            });
                })
                .collectList() // Agrupamos todos los participantes en una List<GetResultsResponse.Participant>
                .map(participantsList -> {

                    // 3. Procesamos los promedios de forma síncrona (ya que los datos están en el aggregator)
                    List<GetResultsResponse.Result> results = new ArrayList<>();

                    for (CategoryAveragesProjection projection : aggregator.averages()) {
                        BigDecimal mediaOrig = projection.mediaOriginalidad() != null ? projection.mediaOriginalidad() : BigDecimal.ZERO;
                        BigDecimal mediaDific = projection.mediaDificultad() != null ? projection.mediaDificultad() : BigDecimal.ZERO;
                        BigDecimal mediaVal = projection.mediaValoracionPersonal() != null ? projection.mediaValoracionPersonal() : BigDecimal.ZERO;

                        // Calculamos la puntuación total (media de las tres categorías)
                        BigDecimal totalScore = mediaOrig.add(mediaDific).add(mediaVal)
                                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

                        // 🔍 Buscamos el usuario correspondiente en la lista en memoria de Keycloak
                        String votedUserIdStr = projection.votedUserId().toString();

                        Optional<UserRepresentation> matchedUser = users.stream()
                                .filter(u -> u.getId().equals(votedUserIdStr))
                                .findFirst();

                        // Extraemos el username si existe, si no ponemos el fallback anterior
                        String username = matchedUser
                                .map(UserRepresentation::getUsername)
                                .orElse(votedUserIdStr);

                        // Extraemos el alias si existe y tiene el atributo, si no ponemos el fallback anterior
                        String alias = matchedUser
                                .map(u -> u.getAttributes() != null && u.getAttributes().get("Alias") != null
                                        ? u.getAttributes().get("Alias").getFirst()
                                        : "Disfraz de " + votedUserIdStr.substring(0, 5))
//                                .orElse("Disfraz de " + votedUserIdStr.substring(0, 5));
                                .orElse("Alias not found");

                        // Si el usuario existe pero el alias viene vacío (""), también usamos el fallback para que no quede en blanco el disfraz
                        if (alias.isBlank()) {
                            alias = "Disfraz de " + votedUserIdStr.substring(0, 5);
                        }

                        results.add(new GetResultsResponse.Result(
                                votedUserIdStr,
                                alias,
                                username,
                                mediaOrig,
                                mediaDific,
                                mediaVal,
                                totalScore
                        ));
                    }

                    // 4. Retornamos el objeto Root combinando ambas listas
                    return new GetResultsResponse.Root(participantsList, results);
                });
    }


    public Mono<Boolean> checkIfUserHasVoted(UserId userId) {

        return repository.userIdVoted(userId.uuid())
                .defaultIfEmpty(false);
    }

    @Builder
    public record GetResultsServiceAggregator(
            @With List<CategoryAveragesProjection> averages
    ) {
    }
}

