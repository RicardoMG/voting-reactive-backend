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
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class GetResultsService {

    private final GetResultsRepository repository;

    private final KeycloakClient keycloakClient;

    public GetResultsService(GetResultsRepository repository, KeycloakClient keycloakClient) {
        this.repository = repository;
        this.keycloakClient = keycloakClient;
    }

    public Mono<GetResultsResponse.Root> getResults(GetResultsCommand command) {
        return buildAggregator(command)
                .flatMap(this::fetchData)
                .flatMap(this::fetchKcUsers)
                .flatMap(this::getParticipants)
                .flatMap(this::calculateResults)
                .flatMap(this::buildResponse);
    }

    private Mono<GetResultsServiceAggregator> buildAggregator(GetResultsCommand command) {
        return Mono.just(GetResultsServiceAggregator.builder().build());
    }

    private Mono<GetResultsServiceAggregator> fetchData(GetResultsServiceAggregator agg) {
        return repository.findCategoryAveragesByLatestVotes()
                .collectList()
                .map(agg::withAverages);
    }

    private Mono<GetResultsServiceAggregator> fetchKcUsers(GetResultsServiceAggregator agg) {
        return Mono.fromCallable(() -> keycloakClient.getUsers())
                .subscribeOn(Schedulers.boundedElastic())
                .map(users -> agg.withKcUsers(users));
    }

    private Mono<GetResultsServiceAggregator> getParticipants(GetResultsServiceAggregator agg) {
        if (agg.kcUsers() == null || agg.kcUsers().isEmpty()) {
            return Mono.just(agg.withParticipants(List.of()));
        }

        return Flux.fromIterable(agg.kcUsers())
                .flatMap(userRepresentation -> {
                    UserId userId = UserId.fromString(userRepresentation.getId());

                    return checkIfUserHasVoted(userId)
                            .map(voted -> {
                                String alias = "";
                                if (userRepresentation.getAttributes() != null
                                        && userRepresentation.getAttributes().get("Alias") != null
                                        && !userRepresentation.getAttributes().get("Alias").isEmpty()) {
                                    alias = userRepresentation.getAttributes().get("Alias").getFirst();
                                }

                                log.debug("## user username: {} alias: {} voted: {}",
                                        userRepresentation.getUsername(), alias, voted);

                                return new GetResultsResponse.Participant(
                                        userRepresentation.getId(),
                                        alias,
                                        userRepresentation.getUsername(),
                                        voted
                                );
                            });
                })
                .collectList()
                .map(agg::withParticipants);
    }

    private Mono<GetResultsServiceAggregator> calculateResults(GetResultsServiceAggregator agg) {
        if (agg.averages() == null || agg.averages().isEmpty()) {
            return Mono.just(agg.withResults(List.of()));
        }

        return Flux.fromIterable(agg.averages())
                .map(projection -> {
                    // 1. Tratamiento seguro de BigDecimals
                    BigDecimal mediaOrig = projection.mediaOriginalidad() != null ? projection.mediaOriginalidad() : BigDecimal.ZERO;
                    BigDecimal mediaDific = projection.mediaDificultad() != null ? projection.mediaDificultad() : BigDecimal.ZERO;
                    BigDecimal mediaVal = projection.mediaValoracionPersonal() != null ? projection.mediaValoracionPersonal() : BigDecimal.ZERO;

                    // 2. Cálculo de la puntuación total
                    BigDecimal totalScore = mediaOrig.add(mediaDific).add(mediaVal)
                            .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

                    String votedUserIdStr = projection.votedUserId().toString();

                    // 3. Buscamos el usuario correspondiente en la lista de Keycloak (en memoria)
                    Optional<UserRepresentation> matchedUser = agg.kcUsers().stream()
                            .filter(u -> u.getId().equals(votedUserIdStr))
                            .findFirst();

                    // 4. Extracción de Username con fallback
                    String username = matchedUser
                            .map(UserRepresentation::getUsername)
                            .orElse(votedUserIdStr);

                    // 5. Control de desbordamiento de String para el fallback del alias
                    String defaultAlias = "Disfraz de " + (votedUserIdStr.length() > 5 ? votedUserIdStr.substring(0, 5) : votedUserIdStr);

                    // 6. Extracción de Alias con doble validación (null/empty/blank)
                    String alias = matchedUser
                            .map(u -> (u.getAttributes() != null && u.getAttributes().get("Alias") != null && !u.getAttributes().get("Alias").isEmpty())
                                    ? u.getAttributes().get("Alias").getFirst()
                                    : defaultAlias)
                            .orElse(defaultAlias);

                    if (alias.isBlank()) {
                        alias = defaultAlias;
                    }

                    // Envolvemos el resultado en el objeto de respuesta
                    return new GetResultsResponse.Result(
                            votedUserIdStr,
                            alias,
                            username,
                            mediaOrig,
                            mediaDific,
                            mediaVal,
                            totalScore
                    );
                })
                .collectList() // Transforma el Flux<Result> en un Mono<List<Result>>
                .map(agg::withResults); // Mapea la lista final dentro del agregador
    }


    private Mono<GetResultsResponse.Root> buildResponse(GetResultsServiceAggregator agg) {
        return Mono.just(new GetResultsResponse.Root(agg.participants(), agg.results()));
    }

    public Mono<Boolean> checkIfUserHasVoted(UserId userId) {

        return repository.userIdVoted(userId.uuid())
                .defaultIfEmpty(false);
    }

    @Builder
    public record GetResultsServiceAggregator(
            @With List<CategoryAveragesProjection> averages,
            @With List<UserRepresentation> kcUsers,
            @With List<GetResultsResponse.Participant> participants,
            @With List<GetResultsResponse.Result> results
    ) {
    }
}

