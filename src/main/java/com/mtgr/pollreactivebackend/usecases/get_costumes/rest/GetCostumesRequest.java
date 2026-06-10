package com.mtgr.pollreactivebackend.usecases.get_costumes.rest;

public record GetCostumesRequest(
        String name,
        String alias,
        String password
) {
}