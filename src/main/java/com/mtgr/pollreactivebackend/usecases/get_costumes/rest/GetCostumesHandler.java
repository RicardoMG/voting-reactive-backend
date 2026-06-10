package com.mtgr.pollreactivebackend.usecases.get_costumes.rest;

import com.mtgr.pollreactivebackend.usecases.get_costumes.application.GetCostumesCommand;
//import com.mtgr.pollreactivebackend.usecases.get_costumes.application.GetCostumesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class GetCostumesHandler {

//    private final GetCostumesService getCostumesService;

//    public GetCostumesHandler(GetCostumesService getCostumesService) {
//        this.getCostumesService = getCostumesService;
//    }

    // Maneja una petición POST leyendo el cuerpo de la solicitud
    public Mono<ServerResponse> postUser(ServerRequest request) {
        List<GetCostumesResponse> costumes = List.of(
                new GetCostumesResponse("550e8400-e29b-41d4-a716-446655440000", "El Caballero Oscuro", "bruce_wayne", false),
                new GetCostumesResponse("660e8400-e29b-41d4-a716-446655440001", "Spiderman", "peter_parker", true),
                new GetCostumesResponse("770e8400-e29b-41d4-a716-446655440002", "Bruja Escarlata", "wanda_maximoff", false)
        );

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(costumes);

//        return request.bodyToMono(GetCostumesRequest.class)
//                .defaultIfEmpty(new GetCostumesRequest( null, null, null))
//                .flatMap(this::validateRequest)
//                .flatMap(this::buildCommand)
//                .flatMap(getCostumesService::upsertProfile)
//                .flatMap(result -> ServerResponse.ok().bodyValue(result))
//                .onErrorResume(error -> {
//                    log.error("## ERROR: ", error);  // ← verás el stack trace completo
//                    return ServerResponse.badRequest().bodyValue(error.getMessage());
//                });
    }

    private Mono<GetCostumesRequest> validateRequest(GetCostumesRequest request) {
        return Mono.just(request);
    }

    private Mono<GetCostumesCommand> buildCommand(GetCostumesRequest request) {
        return Mono.just(
                GetCostumesCommand.builder()
                        .name(request.name())
                        .alias(request.alias())
                        .password(request.password())
                        .build()
        );

    }
}
