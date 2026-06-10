package com.mtgr.pollreactivebackend.persistence;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Table(name = "votes", schema = "poll_reactive_backend")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VoteEntity implements Persistable<UUID> {

    @Id
    private UUID id;
    private UUID userId;
    private UUID votedUserID;
    private BigDecimal originalidad;
    private BigDecimal dificultad;
    private BigDecimal valoracionPersonal;
    private OffsetDateTime createdAt;

    @Transient
    @Builder.Default
    private boolean isNew = true;  // ← siempre INSERT al construir

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }
}
