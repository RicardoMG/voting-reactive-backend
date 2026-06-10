package com.mtgr.votingreactivebackend.usecases.get_results.infraestructure.persistence;

import com.mtgr.votingreactivebackend.usecases.get_results.domain.persistence.GetResultsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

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

    @Override
    public Mono<Boolean> userIdVoted(UUID userId) {
        return repository.userIdVoted(userId);
    }
}
