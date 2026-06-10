package com.mtgr.pollreactivebackend.usecases.vote.application;

public record VoteResult(
        String id,
        String name,
        String alias,
        String password
) {
}