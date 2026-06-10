package com.mtgr.pollreactivebackend.usecases.post_vote.infraestructure.persistence;

import com.mtgr.pollreactivebackend.infraestructure.persistence.VoteEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface PostVoteReactiveCrudRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

}
