package com.mtgr.pollreactivebackend.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import java.util.UUID;

public interface UserReactiveRepository extends ReactiveCrudRepository<UserEntity, UUID> {

}
