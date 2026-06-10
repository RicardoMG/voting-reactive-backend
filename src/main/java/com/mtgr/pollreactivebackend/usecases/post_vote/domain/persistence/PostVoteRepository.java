package com.mtgr.pollreactivebackend.usecases.post_vote.domain.persistence;

import com.mtgr.pollreactivebackend.domain.models.vote.Vote;
import reactor.core.publisher.Mono;

public interface PostVoteRepository {

    Mono<Vote> save(Vote user);

}
