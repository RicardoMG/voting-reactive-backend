package com.mtgr.pollreactivebackend.domain.persistence;

import com.mtgr.pollreactivebackend.domain.models.user.User;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface UserRepository {

    public Mono<User> save(User user);

    public Mono<User> findById(UUID uuid);

    public List<User> findAll();
}
