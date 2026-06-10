package com.mtgr.votingreactivebackend.usecases.get_costumes.application;

import lombok.Builder;

@Builder
public record GetCostumesCommand(
        String userId,
        String name,
        String alias,
        String password
) {
}