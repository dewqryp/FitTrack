package org.dewqryp.fittrackbackend.statistics.controller;

import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.statistics.service.WorkoutStatisticsService;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/statistics/workout-sessions/{sessionId}/volume")
public class WorkoutStatisticsController {
    private final WorkoutStatisticsService workoutStatisticsService;

    public WorkoutStatisticsController(WorkoutStatisticsService workoutStatisticsService) {
        this.workoutStatisticsService = workoutStatisticsService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<WorkoutVolumeResponse> getWorkoutVolume(@PathVariable UUID sessionId, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workoutStatisticsService.getWorkoutVolume(sessionId, user));
    }
}
