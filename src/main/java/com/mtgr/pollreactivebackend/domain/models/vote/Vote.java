package com.mtgr.pollreactivebackend.domain.models.vote;

import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Builder
@Getter
public class Vote {

    private UserId id;
    private UserId userId;
    private UserId votedUserId;
    private BigDecimal originalidad;
    private BigDecimal dificultad;
    private BigDecimal valoracionPersonal;
}
