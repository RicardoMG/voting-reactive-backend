package com.mtgr.pollreactivebackend.persistence;

import com.mtgr.pollreactivebackend.domain.models.user.User;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserAlias;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserName;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserPassword;
import com.mtgr.pollreactivebackend.domain.persistence.ResourceNotFoundException;
import com.mtgr.pollreactivebackend.domain.persistence.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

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
    public Mono<User> save(User user) {
        return Mono.just(user)
                .map(this::fromDomainToEntity)  // isNew = true siempre
                .flatMap(repository::save)
                .map(this::fromEntityToDomain);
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
    public Mono<User> findById(UUID uuid) {
        return repository.findById(uuid) // 1. Busca en la BD (devuelve Mono<UserProfileEntity>)
                .map(this::fromEntityToDomain)          // 2. Si existe, transforma la entidad a dominio
                .switchIfEmpty(Mono.error(() ->         // 3. Si no existe (flujo vacío), emite el error reactivo
                        new ResourceNotFoundException("User profile not found with ID: " + uuid)
                ));
    }


    @Override
    public List<User> findAll() {
        return List.of();
    }

    private User fromEntityToDomain(UserEntity entity) {
        return User.builder()
                .userId(UserId.of(entity.getId()))
                .userName(UserName.of(entity.getName()))
                .userAlias(UserAlias.of(entity.getAlias()))
                .userPassword(UserPassword.of(entity.getPassword()))
                .build();
    }

    private UserEntity fromDomainToEntity(User user) {
        return UserEntity.builder()
                .id(user.getUserId().uuid())
                .name(user.getUserName().name())
                .alias(user.getUserAlias().alias())
                .password(user.getUserPassword().password())
                .build();
    }
}
