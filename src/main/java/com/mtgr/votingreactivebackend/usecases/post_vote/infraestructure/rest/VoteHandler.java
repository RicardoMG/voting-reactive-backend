package com.mtgr.votingreactivebackend.usecases.post_vote.infraestructure.rest;

import com.mtgr.votingreactivebackend.usecases.post_vote.application.VoteCommand;
import com.mtgr.votingreactivebackend.usecases.post_vote.application.PostVoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;

@Slf4j
@Component
public class VoteHandler {

    private final PostVoteService postVoteService;

    public VoteHandler(PostVoteService postVoteService) {
        this.postVoteService = postVoteService;
    }

    // Maneja una petición POST leyendo el cuerpo de la solicitud
    public Mono<ServerResponse> postVote(ServerRequest request) {
        String authHeader = request.headers().firstHeader("Authorization");
        log.info("## Authorization header: {}", authHeader);

        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> (JwtAuthenticationToken) ctx.getAuthentication())

//                .doOnNext(auth -> log.info("## voterId: {}", auth.getToken().getSubject()))
//                .doOnError(err -> log.error("## Error obteniendo principal: ", err))
//                .switchIfEmpty(Mono.fromRunnable(() -> log.warn("## principal está vacío")))
//                .cast(JwtAuthenticationToken.class)

                .doOnNext(auth -> log.info("## voterId: {}", auth.getToken().getSubject()))
                .flatMap(auth -> {
                    String voterId = auth.getToken().getSubject();
                    return request.bodyToMono(VoteRequest.class)
                            .defaultIfEmpty(new VoteRequest(null, null, null, null))
                            .flatMap(this::validateRequest)
                            .flatMap(body -> buildCommand(body, voterId))
                            .flatMap(postVoteService::postVote)
                            .flatMap(result -> ServerResponse.ok().bodyValue(result));
                })
                .onErrorResume(error -> {
                    log.error("## ERROR: ", error);
                    return ServerResponse.badRequest().bodyValue(error.getMessage());
                });
    }

    private Mono<VoteRequest> validateRequest(VoteRequest request) {
//        if (request.id() == null) {
//            return Mono.error(new IllegalArgumentException("El ID del perfil es obligatorio."));
//        }

        return Mono.just(request);
    }

    private Mono<VoteCommand> buildCommand(VoteRequest request, String voterId) {
        log.info("AAA voterId " + voterId);
        return Mono.just(
                VoteCommand.builder()
                        .userId(voterId)
                        .votedUserId(request.votedUserId())
                        .originalidad(request.originalidad())
                        .dificultad(request.dificultad())
                        .valoracionPersonal(request.valoracionPersonal())
                        .build()
        );
    }
}
