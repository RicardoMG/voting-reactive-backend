package com.mtgr.pollreactivebackend.usecases.get_results.domain.persistence;

import com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.persistence.CategoryAveragesProjection;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetResultsRepository {

    Flux<CategoryAveragesProjection> findCategoryAveragesByLatestVotes();

    Mono<Boolean> userIdVoted(UUID userId);
}
