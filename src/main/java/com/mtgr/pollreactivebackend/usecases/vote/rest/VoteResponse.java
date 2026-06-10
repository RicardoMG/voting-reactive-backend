package com.mtgr.pollreactivebackend.usecases.vote.rest;

import java.math.BigDecimal;

public record VoteResponse(
        String userId,
        BigDecimal originalidad,
        BigDecimal dificultad,
        BigDecimal valoracionPersonal
) {
}