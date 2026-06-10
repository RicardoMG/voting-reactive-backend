package com.mtgr.votingreactivebackend.usecases.get_costumes.application;

public record GetCostumesResult(
        String id,
        String name,
        String alias,
        String password
) {
}