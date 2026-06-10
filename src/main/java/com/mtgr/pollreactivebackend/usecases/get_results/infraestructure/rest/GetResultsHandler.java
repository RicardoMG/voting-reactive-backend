package com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.rest;

import com.mtgr.pollreactivebackend.usecases.get_results.application.GetResultsCommand;
import com.mtgr.pollreactivebackend.usecases.get_results.application.GetResultsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class GetResultsHandler {

    private final GetResultsService getResultsService;

    public GetResultsHandler(GetResultsService getResultsService) {
        this.getResultsService = getResultsService;
    }

    public Mono<ServerResponse> getResults(ServerRequest request) {
        log.info("## Solicitando resultados del panel de administración");

        GetResultsCommand command = new GetResultsCommand();


        return getResultsService.getResults(command)
                .doOnNext(root -> log.info("## results size: " + root.results().size()))
                .doOnNext(root -> log.info("## costumes size: " + root.participants().size()))
                .flatMap(resultRoot -> ServerResponse.ok().bodyValue(resultRoot))
                .onErrorResume(error -> {
                    log.error("## ERROR al obtener resultados: ", error);
                    return ServerResponse.badRequest().bodyValue(error.getMessage());
                });
    }

}
