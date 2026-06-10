package com.mtgr.pollreactivebackend.usecases.post_user.rest;

public record PostUserResponse(
        String id,
        String name,
        String alias,
        String Passwrod
) {
}