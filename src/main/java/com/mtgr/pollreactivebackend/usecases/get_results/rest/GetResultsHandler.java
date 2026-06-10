package com.mtgr.pollreactivebackend.usecases.get_results.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
public class GetResultsHandler {

    // TODO: Inyectar aquí tu servicio real de resultados cuando lo tengas listo
    // private final ResultsService resultsService;

    public Mono<ServerResponse> getResults(ServerRequest request) {
        log.info("## Solicitando resultados del panel de administración");

        // Construimos el JSON de ejemplo de forma reactiva empleando los DTOs inferiores
        return Mono.just(buildMockResultsResponse())
                .flatMap(responseDto -> ServerResponse.ok().bodyValue(responseDto))
                .onErrorResume(error -> {
                    log.error("## ERROR al obtener resultados: ", error);
                    return ServerResponse.badRequest().bodyValue(error.getMessage());
                });
    }

    /**
     * Datos mockeados que replican exactamente el JSON requerido por el frontend.
     */
    private GetResultsResponse.Root buildMockResultsResponse() {
        List<GetResultsResponse.CostumeParticipant> costumes = List.of(
                new GetResultsResponse.CostumeParticipant("usr_01", "Pirata del Caribe", "johny_deep", true),
                new GetResultsResponse.CostumeParticipant("usr_02", "Astronauta Retro", "spacex_fan", false)
        );

        List<GetResultsResponse.CostumeResult> results = List.of(
                new GetResultsResponse.CostumeResult("usr_01", "Pirata del Caribe", "johny_deep",
                        new BigDecimal("8.5"), new BigDecimal("9.0"), new BigDecimal("7.8"), new BigDecimal("8.43")),
                new GetResultsResponse.CostumeResult("usr_02", "Astronauta Retro", "spacex_fan",
                        new BigDecimal("6.0"), new BigDecimal("7.5"), new BigDecimal("8.0"), new BigDecimal("7.16"))
        );

        return new GetResultsResponse.Root(costumes, results);
    }
}
