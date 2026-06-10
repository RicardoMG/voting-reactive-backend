package com.mtgr.pollreactivebackend.usecases.get_results.rest;

import java.math.BigDecimal;
import java.util.List;

/**
 * Clase contenedora para agrupar todas las estructuras de datos (DTOs)
 * relacionadas con la respuesta del endpoint de resultados.
 */
public class GetResultsResponse {

    // Record principal que encapsula las dos listas
    public record Root(
            List<CostumeParticipant> costumes,
            List<CostumeResult> results
    ) {}

    // Estructura para el listado de participación
    public record CostumeParticipant(
            String userId,
            String alias,
            String username,
            boolean voted
    ) {}

    // Estructura para el ranking de puntuaciones
    public record CostumeResult(
            String userId,
            String alias,
            String username,
            BigDecimal originalidad,
            BigDecimal dificultad,
            BigDecimal valoracionPersonal,
            BigDecimal totalScore
    ) {}
}
