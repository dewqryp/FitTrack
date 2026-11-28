package org.dewqryp.fittrackbackend.exerciseset.repository;

import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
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
}
