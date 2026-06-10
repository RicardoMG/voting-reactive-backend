package com.mtgr.pollreactivebackend.domain.persistence;

import com.mtgr.pollreactivebackend.domain.models.user.Vote;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface UserRepository {

    public Mono<Vote> save(Vote user);

    public Mono<Vote> findById(UUID uuid);

    public List<Vote> findAll();
}
