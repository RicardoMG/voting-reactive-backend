package com.mtgr.pollreactivebackend.usecases.get_results.domain.persistence;

import com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.persistence.CategoryAveragesProjection;
import reactor.core.publisher.Flux;

public interface GetResultsRepository {

    Flux<CategoryAveragesProjection> findCategoryAveragesByLatestVotes();
}
