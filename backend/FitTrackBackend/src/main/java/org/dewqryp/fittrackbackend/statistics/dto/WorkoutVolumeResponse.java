package org.dewqryp.fittrackbackend.statistics.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WorkoutVolumeResponse(UUID sessionId, BigDecimal totalVolume) {
}
