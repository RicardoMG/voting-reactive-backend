package com.mtgr.votingreactivebackend.usecases.get_costumes.infraestructure.persistence;

import com.mtgr.votingreactivebackend.infraestructure.persistence.VoteEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetCostumesReactiveCrudRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

    @Query("""
        SELECT * FROM poll_reactive_backend.votes 
        WHERE user_id = :userId 
          AND voted_user_id = :votedUserId 
        ORDER BY created_at DESC 
        LIMIT 1
    """)
    Mono<VoteEntity> findLastByUserIdAndVotedUserId(UUID userId, UUID votedUserId);

}
