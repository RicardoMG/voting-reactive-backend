package com.mtgr.pollreactivebackend.usecases.vote.rest;

import java.math.BigDecimal;

public record VoteRequest(
        String votedUserId,
        BigDecimal originalidad,
        BigDecimal dificultad,
        BigDecimal valoracionPersonal
) {
}