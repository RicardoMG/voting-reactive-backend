package com.mtgr.votingreactivebackend.infraestructure.persistence;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import com.mtgr.votingreactivebackend.domain.persistence.ResourceNotFoundException;
import com.mtgr.votingreactivebackend.domain.persistence.VotesRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class VotesRepositoryAdapter implements VotesRepository {

    private VotesReactiveCrudRepository repository;

    public VotesRepositoryAdapter(VotesReactiveCrudRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Vote> findById(UUID uuid) {
        return repository.findById(uuid) // 1. Busca en la BD (devuelve Mono<UserProfileEntity>)
                .map(this::fromEntityToDomain)          // 2. Si existe, transforma la entidad a dominio
                .switchIfEmpty(Mono.error(() ->         // 3. Si no existe (flujo vacío), emite el error reactivo
                        new ResourceNotFoundException("User profile not found with ID: " + uuid)
                ));
    }


    @Override
    public List<Vote> findAll() {
        return List.of();
    }

    private Vote fromEntityToDomain(VoteEntity entity) {
        return Vote.builder()
                .userId(UserId.of(entity.getId()))
                .originalidad(entity.getOriginalidad())
                .dificultad(entity.getDificultad())
                .valoracionPersonal(entity.getValoracionPersonal())
                .build();
    }

    private VoteEntity fromDomainToEntity(Vote vote) {
        return VoteEntity.builder()
                .id(vote.getId().uuid())
                .userId(vote.getUserId().uuid())
                .votedUserID(vote.getVotedUserId().uuid())
                .originalidad(vote.getOriginalidad())
                .dificultad(vote.getDificultad())
                .valoracionPersonal(vote.getValoracionPersonal())
                .createdAt(LocalDateTime.now())
                .build();
    }
}
