package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.rest;

import java.math.BigDecimal;

public record VoteRequest(
        String votedUserId,
        BigDecimal originalidad,
        BigDecimal dificultad,
        BigDecimal valoracionPersonal
) {
}