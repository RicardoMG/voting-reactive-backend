package com.mtgr.pollreactivebackend.usecases.get_costumes.application;

import lombok.Builder;

@Builder
public record GetCostumesCommand(
        String name,
        String alias,
        String password
) {
}