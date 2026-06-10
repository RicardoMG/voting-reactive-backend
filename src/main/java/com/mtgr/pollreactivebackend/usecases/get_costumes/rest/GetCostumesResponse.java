package com.mtgr.pollreactivebackend.usecases.get_costumes.rest;

public record GetCostumesResponse(
        String userId,
        String alias,
        String username,
        boolean voted
) {
}