package com.mtgr.pollreactivebackend.usecases.get_costumes.rest;

import com.mtgr.pollreactivebackend.usecases.get_costumes.application.GetCostumesCommand;
//import com.mtgr.pollreactivebackend.usecases.get_costumes.application.GetCostumesService;
import com.mtgr.pollreactivebackend.usecases.get_costumes.application.GetCostumesService;
import com.mtgr.pollreactivebackend.usecases.vote.rest.VoteRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class GetCostumesHandler {

    private final GetCostumesService getCostumesService;

    public GetCostumesHandler(GetCostumesService getCostumesService) {
        this.getCostumesService = getCostumesService;
    }

    public Mono<ServerResponse> getCostumes(ServerRequest request) {
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> (JwtAuthenticationToken) ctx.getAuthentication())
                .flatMap(auth -> {
                    String voterId = auth.getToken().getSubject();
                    return buildCommand(voterId)
                            .flatMap(getCostumesService::getCostumes)
                            .flatMap(result -> ServerResponse.ok()
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .bodyValue(result));
                })
                .onErrorResume(error -> {
                    log.error("## ERROR: ", error);
                    return ServerResponse.badRequest().bodyValue(error.getMessage());
                });
    }

    private Mono<GetCostumesCommand> buildCommand(String userId) {
        return Mono.just(
                GetCostumesCommand.builder()
                        .userId(userId)
                        .build()
        );
    }
}
