package com.mtgr.pollreactivebackend.persistence;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "users", schema = "poll_reactive_backend")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserEntity implements Persistable<UUID> {

    @Id
    private UUID id;
    private String name;
    private String alias;
    private String password;

    @Transient
    @Builder.Default
    private boolean isNew = true;  // ← siempre INSERT al construir

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }
}
