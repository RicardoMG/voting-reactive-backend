package com.mtgr.pollreactivebackend.persistence;

import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.pollreactivebackend.domain.models.vote.Vote;
import com.mtgr.pollreactivebackend.domain.persistence.ResourceNotFoundException;
import com.mtgr.pollreactivebackend.domain.persistence.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class UserRepositoryAdapter implements UserRepository {

    private UserReactiveRepository repository;

    public UserRepositoryAdapter(UserReactiveRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Vote> save(Vote user) {
        return Mono.just(user)
                .map(this::fromDomainToEntity)  // isNew = true siempre
                .flatMap(repository::save)
                .map(this::fromEntityToDomain);
    }

    public Mono<Vote> findLastVote(UUID userId, UUID votedUserId) {
        return repository.findLastByUserIdAndVotedUserId(userId, votedUserId)
                .map(this::fromEntityToDomain)
//                .switchIfEmpty(Mono.error(() ->
//                        new ResourceNotFoundException("Vote not found for userId: " + userId + " and votedUserId: " + votedUserId)
//                ))
                ;
    }
//    @Override
//    public Mono<User> save(User user) {
//        log.info("# save adapter");
//        return repository.findById(user.getUserId().uuid())
//                .flatMap(existing -> {
//                    // Existe → UPDATE
//                    UserEntity entityToUpdate = fromDomainToEntity(user);
//                    entityToUpdate.setNew(false);  // ← fuerza UPDATE
//                    return repository.save(entityToUpdate);
//                })
//                .switchIfEmpty(Mono.defer(() -> {
//                    // No existe → INSERT
//                    UserEntity entityToInsert = fromDomainToEntity(user);
//                    entityToInsert.setNew(true);   // ← fuerza INSERT
//                    return repository.save(entityToInsert);
//                }))
//                .map(this::fromEntityToDomain);
//    }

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
