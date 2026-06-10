package com.mtgr.pollreactivebackend.usecases.post_user.application;

public record PostUserResult(
        String id,
        String name,
        String alias,
        String password
) {
}