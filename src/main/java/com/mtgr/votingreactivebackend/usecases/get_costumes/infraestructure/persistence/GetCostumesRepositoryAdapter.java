package com.mtgr.votingreactivebackend.usecases.get_costumes.infraestructure.persistence;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import com.mtgr.votingreactivebackend.infraestructure.persistence.VoteEntity;
import com.mtgr.votingreactivebackend.usecases.get_costumes.domain.persistence.GetCostumesRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class GetCostumesRepositoryAdapter implements GetCostumesRepository {

    private GetCostumesReactiveCrudRepository repository;

    public GetCostumesRepositoryAdapter(GetCostumesReactiveCrudRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Vote> findLastVote(UUID userId, UUID votedUserId) {
        return repository.findLastByUserIdAndVotedUserId(userId, votedUserId)
                .map(this::fromEntityToDomain)
//                .switchIfEmpty(Mono.error(() ->
//                        new ResourceNotFoundException("Vote not found for userId: " + userId + " and votedUserId: " + votedUserId)
//                ))
                ;
    }

    private Vote fromEntityToDomain(VoteEntity entity) {
        return Vote.builder()
                .userId(UserId.of(entity.getId()))
                .originalidad(entity.getOriginalidad())
                .dificultad(entity.getDificultad())
                .valoracionPersonal(entity.getValoracionPersonal())
                .build();
    }
}
