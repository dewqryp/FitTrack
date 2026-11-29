package org.dewqryp.fittrackbackend.statistics.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ExerciseWeightProgressionResponse(UUID sessionId, OffsetDateTime startedAt, BigDecimal maxWeight) {
}
