package org.dewqryp.fittrackbackend.statistics.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.workoutsession.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class WorkoutStatisticsService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutSessionRepository workoutSessionRepository;

    public WorkoutStatisticsService(ExerciseSetRepository exerciseSetRepository, ExerciseRepository exerciseRepository, WorkoutSessionRepository workoutSessionRepository) {
        this.exerciseSetRepository = exerciseSetRepository;
        this.exerciseRepository = exerciseRepository;
        this.workoutSessionRepository = workoutSessionRepository;
    }
    @Transactional(readOnly = true)
    public WorkoutVolumeResponse getWorkoutVolume(UUID sessionId, User currentUser) {
        workoutSessionRepository.findByIdAndUser_Id(sessionId, currentUser.getId()).orElseThrow(EntityNotFoundException::new);
        return toWorkoutVolumeResponse(sessionId, exerciseSetRepository.calculateTotalVolume(sessionId, currentUser.getId()));
    }
    @Transactional(readOnly = true)
    public List<ExerciseWeightProgressionResponse> getExerciseWeightProgression(UUID exerciseId, User currentUser) {
        exerciseRepository.findById(exerciseId).orElseThrow(EntityNotFoundException::new);
        return exerciseSetRepository.getExerciseWeightProgression(exerciseId, currentUser.getId());
    }

    private WorkoutVolumeResponse toWorkoutVolumeResponse(UUID sessionId, BigDecimal volume) {
        return new WorkoutVolumeResponse(sessionId, volume);
    }



}
