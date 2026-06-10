package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.persistence;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.domain.models.vote.Vote;
import com.mtgr.votingreactivebackend.infraestructure.persistence.VoteEntity;
import com.mtgr.votingreactivebackend.usecases.post_vote.domain.persistence.PostVoteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Component
public class PostVoteRepositoryAdapter implements PostVoteRepository {

    private PostVoteReactiveCrudRepository repository;

    public PostVoteRepositoryAdapter(PostVoteReactiveCrudRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Vote> save(Vote user) {
        return Mono.just(user)
                .map(this::fromDomainToEntity)  // isNew = true siempre
                .flatMap(repository::save)
                .map(this::fromEntityToDomain);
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
