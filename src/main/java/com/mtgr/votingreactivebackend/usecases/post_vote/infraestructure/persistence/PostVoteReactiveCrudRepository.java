package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.persistence;

import com.mtgr.votingreactivebackend.infraestructure.persistence.VoteEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface PostVoteReactiveCrudRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

}
