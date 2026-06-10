package com.mtgr.votingreactivebackend.infraestructure.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface VotesReactiveCrudRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

}
