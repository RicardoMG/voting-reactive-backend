package com.mtgr.votingreactivebackend.usecases.get_costumes.domain.persistence;

import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetCostumesRepository {

    Mono<Vote> findLastVote(UUID userId, UUID votedUserId);
}
