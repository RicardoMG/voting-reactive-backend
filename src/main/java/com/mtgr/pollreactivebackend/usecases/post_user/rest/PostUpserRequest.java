package com.mtgr.pollreactivebackend.usecases.post_user.rest;

public record PostUpserRequest(
        String name,
        String alias,
        String password
) {
}