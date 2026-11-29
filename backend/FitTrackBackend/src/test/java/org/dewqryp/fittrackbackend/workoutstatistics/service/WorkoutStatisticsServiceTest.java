package org.dewqryp.fittrackbackend.workoutstatistics.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exercise.entity.Exercise;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse;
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
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkoutStatisticsServiceTest {
    @Mock
    private ExerciseSetRepository exerciseSetRepository;
    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private WorkoutSessionRepository workoutSessionRepository;
    @InjectMocks
    private WorkoutStatisticsService workoutStatisticsService;

    @Test
    void shouldReturnWorkoutVolume(){
        UUID sessionId = UUID.randomUUID();
        User user = createUser();
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setId(sessionId);
        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, user.getId())).thenReturn(Optional.of(workoutSession));
        when(exerciseSetRepository.calculateTotalVolume(sessionId, user.getId())).thenReturn(BigDecimal.valueOf(2440));
        WorkoutVolumeResponse response = workoutStatisticsService.getWorkoutVolume(sessionId, user);
        assertEquals(0, response.totalVolume().compareTo(BigDecimal.valueOf(2440)));
        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, user.getId());

        verify(exerciseSetRepository).calculateTotalVolume(sessionId, user.getId());
    }
    @Test
    void shouldReturnZeroWhenWorkoutHasNoExerciseSets() {
        UUID sessionId = UUID.randomUUID();
        User user = createUser();

        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setId(sessionId);

        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, user.getId())).thenReturn(Optional.of(workoutSession));

        when(exerciseSetRepository.calculateTotalVolume(sessionId, user.getId())).thenReturn(BigDecimal.ZERO);

        WorkoutVolumeResponse volume = workoutStatisticsService.getWorkoutVolume(sessionId, user);

        assertEquals(0, volume.totalVolume().compareTo(BigDecimal.ZERO));

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, user.getId());
        verify(exerciseSetRepository).calculateTotalVolume(sessionId, user.getId());
    }

    @Test
    void shouldThrowExceptionWhenWorkoutSessionDoesNotExist() {
        UUID sessionId = UUID.randomUUID();

        User user = createUser();


        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, user.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> workoutStatisticsService.getWorkoutVolume(sessionId, user));

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, user.getId());
        verifyNoInteractions(exerciseSetRepository);
    }

    @Test
    void shouldThrowExceptionWhenWorkoutSessionBelongsToAnotherUser() {
        UUID sessionId = UUID.randomUUID();
        User anotherUser = createUser();

        when(workoutSessionRepository.findByIdAndUser_Id(sessionId, anotherUser.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> workoutStatisticsService.getWorkoutVolume(sessionId, anotherUser));

        verify(workoutSessionRepository).findByIdAndUser_Id(sessionId, anotherUser.getId());
        verifyNoInteractions(exerciseSetRepository);
    }

    @Test
    void shouldReturnExerciseWeightProgression() {
        UUID exerciseId = UUID.randomUUID();
        User user = createUser();

        List<ExerciseWeightProgressionResponse> expected = List.of(new ExerciseWeightProgressionResponse(UUID.randomUUID(), OffsetDateTime.now().minusDays(2), BigDecimal.valueOf(80)), new ExerciseWeightProgressionResponse(UUID.randomUUID(), OffsetDateTime.now().minusDays(1), BigDecimal.valueOf(85)));

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(mock(Exercise.class)));

        when(exerciseSetRepository.getExerciseWeightProgression(exerciseId, user.getId())).thenReturn(expected);

        List<ExerciseWeightProgressionResponse> result = workoutStatisticsService.getExerciseWeightProgression(exerciseId, user);

        assertEquals(expected, result);

        verify(exerciseSetRepository).getExerciseWeightProgression(exerciseId, user.getId());
    }

    @Test
    void shouldReturnEmptyListWhenProgressionDoesNotExist() {
        UUID exerciseId = UUID.randomUUID();
        User user = createUser();

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(mock(Exercise.class)));

        when(exerciseSetRepository.getExerciseWeightProgression(exerciseId, user.getId())).thenReturn(List.of());

        List<ExerciseWeightProgressionResponse> result = workoutStatisticsService.getExerciseWeightProgression(exerciseId, user);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenExerciseDoesNotExist() {
        UUID exerciseId = UUID.randomUUID();
        User user = createUser();

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> workoutStatisticsService.getExerciseWeightProgression(exerciseId, user));

        verifyNoInteractions(exerciseSetRepository);
    }

    @Test
    void shouldUseCurrentUserIdWhenGettingProgression() {
        UUID exerciseId = UUID.randomUUID();
        User user = createUser();

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(mock(Exercise.class)));

        when(exerciseSetRepository.getExerciseWeightProgression(exerciseId, user.getId())).thenReturn(List.of());

        workoutStatisticsService.getExerciseWeightProgression(exerciseId, user);

        verify(exerciseSetRepository).getExerciseWeightProgression(exerciseId, user.getId());
    }

    private User createUser() {
        User user = new User("Test", "User", "test-" + UUID.randomUUID() + "@example.com", "hashed-password");
        user.setId(UUID.randomUUID());
        return user;
    }

}
