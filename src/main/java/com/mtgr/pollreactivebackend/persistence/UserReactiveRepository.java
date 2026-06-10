package com.mtgr.pollreactivebackend.persistence;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserReactiveRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

    @Query("SELECT * FROM poll_reactive_backend.votes WHERE user_id = :userId AND voted_user_id = :votedUserId ORDER BY created_at DESC LIMIT 1")
    Mono<VoteEntity> findLastByUserIdAndVotedUserId(UUID userId, UUID votedUserId);

}
