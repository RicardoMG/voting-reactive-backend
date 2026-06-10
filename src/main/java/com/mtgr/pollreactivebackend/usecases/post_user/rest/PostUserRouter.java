package com.mtgr.pollreactivebackend.usecases.post_user.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class PostUserRouter {

    @Bean
    public RouterFunction<ServerResponse> upsertUserRoutes(PostUserHandler handler) {
        return route(POST("/user"), handler::postUser);
    }
}
