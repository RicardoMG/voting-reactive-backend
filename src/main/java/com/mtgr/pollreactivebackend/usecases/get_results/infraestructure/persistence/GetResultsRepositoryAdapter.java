package com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.persistence;

import com.mtgr.pollreactivebackend.usecases.get_results.domain.persistence.GetResultsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Slf4j
@Component
public class GetResultsRepositoryAdapter implements GetResultsRepository {

    private GetResultsReactiveCrudRepository repository;

    public GetResultsRepositoryAdapter(GetResultsReactiveCrudRepository repository) {
        this.repository = repository;
    }

    @Override
    public Flux<CategoryAveragesProjection> findCategoryAveragesByLatestVotes() {
        return repository.findCategoryAveragesByLatestVotes();
    }
}
