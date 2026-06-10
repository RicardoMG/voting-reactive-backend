package com.mtgr.votingreactivebackend.usecases.post_vote.domain.persistence;

import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import reactor.core.publisher.Mono;

public interface PostVoteRepository {

    Mono<Vote> save(Vote user);

}
