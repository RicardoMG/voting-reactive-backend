package com.mtgr.pollreactivebackend.usecases.post_user.rest;

import com.mtgr.pollreactivebackend.usecases.post_user.application.PostUserCommand;
import com.mtgr.pollreactivebackend.usecases.post_user.application.PostUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class PostUserHandler {

    private final PostUserService postUserService;

    public PostUserHandler(PostUserService postUserService) {
        this.postUserService = postUserService;
    }

    // Maneja una petición POST leyendo el cuerpo de la solicitud
    public Mono<ServerResponse> postUser(ServerRequest request) {
        return request.bodyToMono(PostUpserRequest.class)
                .defaultIfEmpty(new PostUpserRequest( null, null, null))
                .flatMap(this::validateRequest)
                .flatMap(this::buildCommand)
                .flatMap(postUserService::upsertProfile)
                .flatMap(result -> ServerResponse.ok().bodyValue(result))
                .onErrorResume(error -> {
                    log.error("## ERROR: ", error);  // ← verás el stack trace completo
                    return ServerResponse.badRequest().bodyValue(error.getMessage());
                });
//                .onErrorResume(error -> ServerResponse.badRequest()
//                        .bodyValue("El cuerpo de la petición no cumple con el contrato requerido."));
    }

    private Mono<PostUpserRequest> validateRequest(PostUpserRequest request) {
//        if (request.id() == null) {
//            return Mono.error(new IllegalArgumentException("El ID del perfil es obligatorio."));
//        }

        return Mono.just(request);
    }

    private Mono<PostUserCommand> buildCommand(PostUpserRequest request) {
        return Mono.just(
                PostUserCommand.builder()
                        .name(request.name())
                        .alias(request.alias())
                        .password(request.password())
                        .build()
        );

    }
}
