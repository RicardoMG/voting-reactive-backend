package com.mtgr.pollreactivebackend.usecases.get_results.application;

import com.mtgr.pollreactivebackend.usecases.get_results.domain.persistence.GetResultsRepository;
import com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.persistence.CategoryAveragesProjection;
import com.mtgr.pollreactivebackend.usecases.get_results.infraestructure.rest.GetResultsResponse;
import lombok.Builder;
import lombok.With;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class GetResultsService {

    private final GetResultsRepository repository;

    public GetResultsService(GetResultsRepository repository) {
        this.repository = repository;
    }

    public Mono<GetResultsResponse.Root> getResults(GetResultsCommand command) {
        return buildAggregator(command)
                .flatMap(this::fetchDatabaseData)
                .flatMap(this::buildResponse);
    }

    private Mono<GetResultsServiceAggregator> buildAggregator(GetResultsCommand command) {
        return Mono.just(GetResultsServiceAggregator.builder().build());
    }

    private Mono<GetResultsServiceAggregator> fetchDatabaseData(GetResultsServiceAggregator aggregator) {
        // Obtenemos las medias de la BD de forma reactiva y las acumulamos en una lista
        return repository.findCategoryAveragesByLatestVotes()
                .doOnNext(projection -> log.info("Categoría procesada: {}", projection))
                .collectList()
                .map(aggregator::withAverages);
    }

    private Mono<GetResultsResponse.Root> buildResponse(GetResultsServiceAggregator aggregator) {
        List<GetResultsResponse.Result> results = new ArrayList<>();

        // TODO: De momento dejamos vacío o mockeado "costumes" hasta que inyectes tu servicio de usuarios
        List<GetResultsResponse.Participant> participants = List.of();

        for (CategoryAveragesProjection projection : aggregator.averages()) {
            BigDecimal mediaOrig = projection.mediaOriginalidad() != null ? projection.mediaOriginalidad() : BigDecimal.ZERO;
            BigDecimal mediaDific = projection.mediaDificultad() != null ? projection.mediaDificultad() : BigDecimal.ZERO;
            BigDecimal mediaVal = projection.mediaValoracionPersonal() != null ? projection.mediaValoracionPersonal() : BigDecimal.ZERO;

            // Calculamos la puntuación total (media de las tres categorías)
            BigDecimal totalScore = mediaOrig.add(mediaDific).add(mediaVal)
                    .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

            // TODO: Mapear id a alias/username reales consultando tu sistema de usuarios
            results.add(new GetResultsResponse.Result(
                    projection.votedUserId().toString(),
                    "Disfraz de " + projection.votedUserId().toString().substring(0, 5),
                    "usuario_" + projection.votedUserId().toString().substring(0, 5),
                    mediaOrig,
                    mediaDific,
                    mediaVal,
                    totalScore
            ));
        }

        return Mono.just(new GetResultsResponse.Root(participants, results));
    }

    @Builder
    public record GetResultsServiceAggregator(
            @With List<CategoryAveragesProjection> averages
    ) {
    }
}

