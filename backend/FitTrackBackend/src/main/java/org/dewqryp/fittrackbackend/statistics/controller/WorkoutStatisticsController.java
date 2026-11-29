package org.dewqryp.fittrackbackend.statistics.controller;

import org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.statistics.service.WorkoutStatisticsService;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/statistics")
public class WorkoutStatisticsController {
    private final WorkoutStatisticsService workoutStatisticsService;

    public WorkoutStatisticsController(WorkoutStatisticsService workoutStatisticsService) {
        this.workoutStatisticsService = workoutStatisticsService;
    }

    @GetMapping("/workout-sessions/{sessionId}/volume")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<WorkoutVolumeResponse> getWorkoutVolume(@PathVariable UUID sessionId, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workoutStatisticsService.getWorkoutVolume(sessionId, user));
    }
    @GetMapping("/exercises/{exerciseId}/weight-progression")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ExerciseWeightProgressionResponse>> getWeightProgression(@PathVariable UUID exerciseId, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workoutStatisticsService.getExerciseWeightProgression(exerciseId, user));
    }



}
