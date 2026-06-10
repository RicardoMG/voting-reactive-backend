package com.mtgr.votingreactivebackend.usecases.post_vote.application;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record VoteCommand(
        String userId,
        String votedUserId,
        BigDecimal originalidad,
        BigDecimal dificultad,
        BigDecimal valoracionPersonal
) {
}