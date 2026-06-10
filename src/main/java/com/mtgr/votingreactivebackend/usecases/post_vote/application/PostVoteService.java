package com.mtgr.votingreactivebackend.usecases.post_vote.application;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import com.mtgr.votingreactivebackend.usecases.post_vote.domain.persistence.PostVoteRepository;
import com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.rest.VoteResponse;
import lombok.Builder;
import lombok.With;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PostVoteService {

    private final PostVoteRepository repository;

    public PostVoteService(PostVoteRepository repository) {
        this.repository = repository;
    }

    public Mono<VoteResponse> postVote(VoteCommand command) {
        //validate data
        //save data into database
        //build result

        return buildAggregator(command)
                .flatMap(this::saveData)
                .flatMap(this::doStuff)
                .flatMap(this::buildResponse);
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> buildAggregator(VoteCommand command) {
        System.out.println(command);

        Vote vote = Vote.builder()
                .id(UserId.random())
                .userId(UserId.fromString(command.userId()))
                .votedUserId(UserId.fromString(command.votedUserId()))
                .originalidad(command.originalidad())
                .dificultad(command.dificultad())
                .valoracionPersonal(command.valoracionPersonal())
                .build();

        return Mono.just(UpsertUserServiceProfileSeriviceAggregator.builder()
                .user(vote)
                .build());
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> saveData(UpsertUserServiceProfileSeriviceAggregator aggregator) {
        return repository.save(aggregator.user)
                .map(aggregator::withSavedUser);
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> doStuff(UpsertUserServiceProfileSeriviceAggregator aggregator) {
        return Mono.just(aggregator);
    }

    private Mono<VoteResponse> buildResponse(UpsertUserServiceProfileSeriviceAggregator aggregator) {
        return Mono.just(
                new VoteResponse(
                        aggregator.savedUser.getUserId().uuid().toString(),
                        aggregator.savedUser.getOriginalidad(),
                        aggregator.savedUser.getDificultad(),
                        aggregator.savedUser.getValoracionPersonal()));
    }

    @Builder
    public record UpsertUserServiceProfileSeriviceAggregator(
            @With Vote user,
            @With Vote savedUser
    ) {
    }
}
