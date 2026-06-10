package com.mtgr.votingreactivebackend.usecases.get_costumes.infraestructure.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class GetCosumtesRouter {

    @Bean
    public RouterFunction<ServerResponse> getCostumesRoutes(GetCostumesHandler handler) {
        return route(GET("/costumes"), handler::getCostumes);
    }
}
