package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.rest;

import java.math.BigDecimal;

public record VoteResponse(
        String userId,
        BigDecimal originalidad,
        BigDecimal dificultad,
        BigDecimal valoracionPersonal
) {
}