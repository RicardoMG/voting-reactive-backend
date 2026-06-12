package com.mtgr.votingreactivebackend.usecases.get_results.application;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.infraestructure.keycloak.KeycloakClient;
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
        return Mono.just(GetResultsServiceAggregator.builder().build())
                .flatMap(this::fetchData)
                .flatMap(this::fetchKcUsers)
                .flatMap(this::getParticipants)
                .flatMap(this::calculateResults)
                .flatMap(this::buildResponse);
    }

    private Mono<GetResultsServiceAggregator> fetchData(GetResultsServiceAggregator agg) {
        return repository.findCategoryAveragesByLatestVotes()
                .collectList()
                .map(agg::withAverages);
    }

    private Mono<GetResultsServiceAggregator> fetchKcUsers(GetResultsServiceAggregator agg) {
        return Mono.fromCallable(keycloakClient::getUsers)
                .subscribeOn(Schedulers.boundedElastic())
                .map(agg::withKcUsers);
    }

    private Mono<GetResultsServiceAggregator> getParticipants(GetResultsServiceAggregator agg) {
        if (agg.kcUsers() == null || agg.kcUsers().isEmpty()) {
            return Mono.just(agg.withParticipants(List.of()));
        }

        return Flux.fromIterable(agg.kcUsers())
                .flatMap(user -> checkIfUserHasVoted(UserId.fromString(user.getId()))
                        .map(voted -> {
                            String alias = extractAlias(user);
                            log.debug("## user username: {} alias: {} voted: {}", user.getUsername(), alias, voted);
                            return new GetResultsResponse.Participant(user.getId(), alias, user.getUsername(), voted);
                        }))
                .collectList()
                .map(agg::withParticipants);
    }

    private Mono<GetResultsServiceAggregator> calculateResults(GetResultsServiceAggregator agg) {
        if (agg.averages() == null || agg.averages().isEmpty()) {
            return Mono.just(agg.withResults(List.of()));
        }

        return Flux.fromIterable(agg.averages())
                .map(projection -> toResult(projection, agg.kcUsers()))
                .collectList()
                .map(agg::withResults);
    }

    private GetResultsResponse.Result toResult(CategoryAveragesProjection projection, List<UserRepresentation> kcUsers) {
        BigDecimal mediaOrig = orZero(projection.mediaOriginalidad());
        BigDecimal mediaDific = orZero(projection.mediaDificultad());
        BigDecimal mediaVal = orZero(projection.mediaValoracionPersonal());

        BigDecimal totalScore = mediaOrig.add(mediaDific).add(mediaVal)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

        String votedUserIdStr = projection.votedUserId().toString();

        Optional<UserRepresentation> matchedUser = kcUsers.stream()
                .filter(u -> u.getId().equals(votedUserIdStr))
                .findFirst();

        String username = matchedUser.map(UserRepresentation::getUsername).orElse(null);
        String alias = matchedUser.map(this::extractAlias).orElse(null);

        return new GetResultsResponse.Result(
                votedUserIdStr, alias, username,
                mediaOrig, mediaDific, mediaVal, totalScore
        );
    }

    private Mono<GetResultsResponse.Root> buildResponse(GetResultsServiceAggregator agg) {
        return Mono.just(new GetResultsResponse.Root(agg.participants(), agg.results()));
    }

    public Mono<Boolean> checkIfUserHasVoted(UserId userId) {
        return repository.userIdVoted(userId.uuid())
                .defaultIfEmpty(false);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Extracts alias from a Keycloak user, falling back to empty string.
     */
    private String extractAlias(UserRepresentation user) {
        if (user.getAttributes() == null) return "";
        List<String> aliases = user.getAttributes().get("alias");
        return (aliases != null && !aliases.isEmpty()) ? aliases.getFirst() : "";
    }

    private BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    // ── Aggregator ───────────────────────────────────────────────────────────

    @Builder
    public record GetResultsServiceAggregator(
            @With List<CategoryAveragesProjection> averages,
            @With List<UserRepresentation> kcUsers,
            @With List<GetResultsResponse.Participant> participants,
            @With List<GetResultsResponse.Result> results
    ) {
    }
}