package com.mtgr.votingreactivebackend.usecases.get_results.infraestructure.persistence;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoryAveragesProjection(
        UUID votedUserId,
        BigDecimal mediaOriginalidad,
        BigDecimal mediaDificultad,
        BigDecimal mediaValoracionPersonal
) {
}
