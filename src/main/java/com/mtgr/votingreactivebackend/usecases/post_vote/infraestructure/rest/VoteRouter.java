package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class VoteRouter {

    @Bean
    public RouterFunction<ServerResponse> upsertUserRoutes(VoteHandler handler) {
        return route(POST("/vote"), handler::postVote);
    }
}
