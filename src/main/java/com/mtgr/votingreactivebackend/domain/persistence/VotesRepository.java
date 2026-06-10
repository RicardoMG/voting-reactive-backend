package com.mtgr.votingreactivebackend.domain.persistence;

import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface VotesRepository {

    Mono<Vote> findById(UUID uuid);

    List<Vote> findAll();

}
