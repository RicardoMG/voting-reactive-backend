package com.mtgr.votingreactivebackend.usecases.get_costumes.infraestructure.rest;

public record GetCostumesResponse(
        String userId,
        String alias,
        String username,
        boolean voted
) {
}