package com.mtgr.votingreactivebackend.usecases.get_results.infraestructure.persistence;

import com.mtgr.votingreactivebackend.infraestructure.persistence.VoteEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetResultsReactiveCrudRepository extends ReactiveCrudRepository<VoteEntity, UUID> {

    @Query("""
                WITH ultimos_votos AS (
                    SELECT 
                        voted_user_id,
                        originalidad,
                        dificultad,
                        valoracion_personal,
                        ROW_NUMBER() OVER (
                            PARTITION BY user_id, voted_user_id 
                            ORDER BY created_at DESC
                        ) as fila
                    FROM poll_reactive_backend.votes
                )
                SELECT 
                    voted_user_id,
                    ROUND(AVG(originalidad), 2) as media_originalidad,
                    ROUND(AVG(dificultad), 2) as media_dificultad,
                    ROUND(AVG(valoracion_personal), 2) as media_valoracion_personal
                FROM ultimos_votos
                WHERE fila = 1
                GROUP BY voted_user_id
            """)
    Flux<CategoryAveragesProjection> findCategoryAveragesByLatestVotes();

    @Query("""
                SELECT EXISTS (
                SELECT 1
                FROM poll_reactive_backend.votes
                WHERE user_id = :userId
            );
            """)
    Mono<Boolean> userIdVoted(UUID userId);


}
