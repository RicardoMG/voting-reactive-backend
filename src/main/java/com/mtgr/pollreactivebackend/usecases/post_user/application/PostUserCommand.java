package com.mtgr.pollreactivebackend.usecases.post_user.application;

import lombok.Builder;

@Builder
public record PostUserCommand(
        String id,
        String name,
        String alias,
        String password
) {
}