package com.mtgr.votingreactivebackend.usecases.get_costumes.infraestructure.rest;

public record GetCostumesRequest(
        String name,
        String alias,
        String password
) {
}