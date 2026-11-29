package org.dewqryp.fittrackbackend.workoutstatistics.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.statistics.service.WorkoutStatisticsService;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.workoutsession.entity.WorkoutSession;
import org.dewqryp.fittrackbackend.workoutsession.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkoutStatisticsServiceTest {
    @Mock
    private ExerciseSetRepository exerciseSetRepository;
    @Mock
    private WorkoutSessionRepository workoutSessionRepository;
    @InjectMocks
    private WorkoutStatisticsService workoutStatisticsService;

    @Test
    void shouldReturnWorkoutVolume(){
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        User user = new User("User", "User", "user@example.com", "hashed-password");
        user.setId(userId);
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setId(sessionId);
        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, userId)).thenReturn(Optional.of(workoutSession));
        when(exerciseSetRepository.calculateTotalVolume(sessionId, userId)).thenReturn(BigDecimal.valueOf(2440));
        WorkoutVolumeResponse response = workoutStatisticsService.getWorkoutVolume(sessionId, user);
        assertEquals(0, response.totalVolume().compareTo(BigDecimal.valueOf(2440)));
        verify(workoutSessionRepository)
                .findByIdAndUser_Id(sessionId, userId);

        verify(exerciseSetRepository)
                .calculateTotalVolume(sessionId, userId);
    }
    @Test
    void shouldReturnZeroWhenWorkoutHasNoExerciseSets() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        User user = new User("User", "User", "user@example.com", "hashed-password");
        user.setId(userId);

        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setId(sessionId);

        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, userId)).thenReturn(Optional.of(workoutSession));

        when(exerciseSetRepository.calculateTotalVolume(sessionId, userId)).thenReturn(BigDecimal.ZERO);

        WorkoutVolumeResponse volume = workoutStatisticsService.getWorkoutVolume(sessionId, user);

        assertEquals(0, volume.totalVolume().compareTo(BigDecimal.ZERO));

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, userId);
        verify(exerciseSetRepository).calculateTotalVolume(sessionId, userId);
    }

    @Test
    void shouldThrowExceptionWhenWorkoutSessionDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        User user = new User("User", "User", "user@example.com", "hashed-password");
        user.setId(userId);

        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workoutStatisticsService.getWorkoutVolume(sessionId, user)
        );

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, userId);
        verifyNoInteractions(exerciseSetRepository);
    }

    @Test
    void shouldThrowExceptionWhenWorkoutSessionBelongsToAnotherUser() {
        UUID ownerId = UUID.randomUUID();
        UUID anotherUserId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        User anotherUser = new User(
                "Another", "User", "another@example.com", "hashed-password"
        );
        anotherUser.setId(anotherUserId);

        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, anotherUserId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workoutStatisticsService.getWorkoutVolume(sessionId, anotherUser)
        );

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, anotherUserId);
        verifyNoInteractions(exerciseSetRepository);
    }


}
