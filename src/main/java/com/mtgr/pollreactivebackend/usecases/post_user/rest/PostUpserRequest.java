package com.mtgr.pollreactivebackend.usecases.post_user.rest;

public record PostUpserRequest(
        String id,
        String name,
        String alias,
        String password
) {
}