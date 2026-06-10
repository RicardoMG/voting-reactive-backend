package com.mtgr.pollreactivebackend.usecases.post_vote.application;

public record VoteResult(
        String id,
        String name,
        String alias,
        String password
) {
}