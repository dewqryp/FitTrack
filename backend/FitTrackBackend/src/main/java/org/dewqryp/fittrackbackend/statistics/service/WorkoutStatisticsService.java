package org.dewqryp.fittrackbackend.statistics.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.workoutsession.entity.WorkoutSession;
import org.dewqryp.fittrackbackend.workoutsession.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WorkoutStatisticsService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final WorkoutSessionRepository workoutSessionRepository;

    public WorkoutStatisticsService(ExerciseSetRepository exerciseSetRepository, WorkoutSessionRepository workoutSessionRepository) {
        this.exerciseSetRepository = exerciseSetRepository;
        this.workoutSessionRepository = workoutSessionRepository;
    }
    @Transactional(readOnly = true)
    public WorkoutVolumeResponse getWorkoutVolume(UUID sessionId, User currentUser) {
        workoutSessionRepository.findByIdAndUser_Id(sessionId, currentUser.getId()).orElseThrow(EntityNotFoundException::new);
        return toResponse(sessionId, exerciseSetRepository.calculateTotalVolume(sessionId, currentUser.getId()));
    }
    private WorkoutVolumeResponse toResponse(UUID sessionId, BigDecimal volume) {
        return new WorkoutVolumeResponse(sessionId, volume);
    }
}
