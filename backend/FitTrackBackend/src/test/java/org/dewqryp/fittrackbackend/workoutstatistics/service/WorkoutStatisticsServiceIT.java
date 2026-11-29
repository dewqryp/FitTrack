package org.dewqryp.fittrackbackend.workoutstatistics.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exercise.entity.Exercise;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.statistics.service.WorkoutStatisticsService;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.dewqryp.fittrackbackend.workout.entity.WorkoutPlan;
import org.dewqryp.fittrackbackend.workout.repository.WorkoutPlanRepository;
import org.dewqryp.fittrackbackend.workoutsession.entity.WorkoutSession;
import org.dewqryp.fittrackbackend.workoutsession.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class WorkoutStatisticsServiceIT {
    @Autowired
    private WorkoutStatisticsService workoutStatisticsService;
    @Autowired
    private ExerciseSetRepository exerciseSetRepository;
    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @Test
    void shouldCalculateWorkoutVolume() {
        User user = userRepository.save(new User("User", "User", "volume-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        WorkoutSession session = new WorkoutSession(user, null, "Volume test");
        session.setStartedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", user));

        exerciseSetRepository.saveAll(List.of(new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(80)), new ExerciseSet(savedSession, exercise, 2, 10, BigDecimal.valueOf(80)), new ExerciseSet(savedSession, exercise, 3, 8, BigDecimal.valueOf(85))));

        exerciseSetRepository.flush();

        WorkoutVolumeResponse volume = workoutStatisticsService.getWorkoutVolume(savedSession.getId(), user);

        assertEquals(0, BigDecimal.valueOf(2440).compareTo(volume.totalVolume()));
    }

    @Test
    void shouldReturnZeroWhenWorkoutHasNoExerciseSets() {
        User user = userRepository.save(new User("User", "User", "empty-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        WorkoutSession session = new WorkoutSession(user, null, "Empty workout");
        session.setStartedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        WorkoutVolumeResponse volume = workoutStatisticsService.getWorkoutVolume(savedSession.getId(), user);

        assertEquals(0, BigDecimal.ZERO.compareTo(volume.totalVolume()));
    }

    @Test
    void shouldThrowExceptionWhenWorkoutBelongsToAnotherUser() {
        User owner = userRepository.save(new User("Owner", "User", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        User anotherUser = userRepository.save(new User("Another", "User", "another-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        WorkoutSession session = new WorkoutSession(owner, null, "Private workout");
        session.setStartedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        assertThrows(EntityNotFoundException.class, () -> workoutStatisticsService.getWorkoutVolume(savedSession.getId(), anotherUser));
    }



}
