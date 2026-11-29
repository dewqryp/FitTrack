package org.dewqryp.fittrackbackend.exerciseset.repository;

import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
import org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExerciseSetRepository extends JpaRepository<ExerciseSet, UUID> {
    Optional<ExerciseSet> findByIdAndWorkoutSession_IdAndWorkoutSession_User_Id(UUID id, UUID workoutSessionId, UUID userId);

    List<ExerciseSet> findAllByWorkoutSession_IdOrderBySetNumberAsc(UUID workoutSessionId);
    boolean existsByWorkoutSession_IdAndExercise_IdAndSetNumber(UUID workoutSessionId, UUID exerciseId, int setNumber);
    boolean existsByWorkoutSession_IdAndExercise_IdAndSetNumberAndIdNot(UUID workoutSessionId, UUID exerciseId, int setNumber, UUID id);

    @Query("""
    SELECT COALESCE(SUM(es.weight * es.reps), 0)
    FROM ExerciseSet es
    WHERE es.workoutSession.id = :sessionId 
    AND es.workoutSession.user.id = :userId
""")
    BigDecimal calculateTotalVolume(@Param("sessionId" ) UUID sessionId, @Param("userId") UUID userId);
    @Query("""
    SELECT new org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse(
        ws.id,
        ws.startedAt,
        MAX(es.weight)
    )
    FROM ExerciseSet es
    JOIN es.workoutSession ws
    WHERE es.exercise.id = :exerciseId
      AND ws.user.id = :userId
      AND ws.finishedAt IS NOT NULL
    GROUP BY ws.id, ws.startedAt
    ORDER BY ws.startedAt ASC
    """)
    List<ExerciseWeightProgressionResponse> getExerciseWeightProgression(@Param("exerciseId") UUID exerciseId, @Param("userId") UUID userId);
}
