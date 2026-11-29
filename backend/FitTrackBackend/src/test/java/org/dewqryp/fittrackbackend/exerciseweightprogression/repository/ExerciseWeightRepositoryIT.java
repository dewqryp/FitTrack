package org.dewqryp.fittrackbackend.exerciseweightprogression.repository;

import org.dewqryp.fittrackbackend.exercise.entity.Exercise;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.statistics.dto.ExerciseWeightProgressionResponse;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;


@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ExerciseWeightRepositoryIT {
    @Autowired
    private ExerciseSetRepository exerciseSetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @Test
    void shouldReturnMaximumWeightForEachWorkoutSession(){
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        WorkoutSession firstWorkoutSession = new WorkoutSession(user, null, "First session");
        firstWorkoutSession.setStartedAt(OffsetDateTime.now().minusDays(10));
        firstWorkoutSession.setFinishedAt(OffsetDateTime.now().minusDays(10));
        WorkoutSession secondWorkoutSession = new WorkoutSession(user, null, "Second session");
        secondWorkoutSession.setStartedAt(OffsetDateTime.now().minusDays(9));
        secondWorkoutSession.setFinishedAt(OffsetDateTime.now().minusDays(9));
        WorkoutSession thirdWorkoutSession = new WorkoutSession(user, null, "Third session");
        thirdWorkoutSession.setStartedAt(OffsetDateTime.now().minusDays(8));
        thirdWorkoutSession.setFinishedAt(OffsetDateTime.now().minusDays(8));
        workoutSessionRepository.saveAll(List.of(firstWorkoutSession,secondWorkoutSession,thirdWorkoutSession));
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        exerciseSetRepository.save(new ExerciseSet(firstWorkoutSession, exercise,  1, 12, BigDecimal.valueOf(60)));
        exerciseSetRepository.save(new ExerciseSet(firstWorkoutSession, exercise,  2, 12, BigDecimal.valueOf(65)));
        exerciseSetRepository.save(new ExerciseSet(secondWorkoutSession, exercise,  1, 12, BigDecimal.valueOf(70)));
        exerciseSetRepository.save(new ExerciseSet(secondWorkoutSession, exercise,  2, 12, BigDecimal.valueOf(75)));
        exerciseSetRepository.save(new ExerciseSet(thirdWorkoutSession, exercise,  1, 12, BigDecimal.valueOf(80)));
        exerciseSetRepository.save(new ExerciseSet(thirdWorkoutSession, exercise,  2, 12, BigDecimal.valueOf(85)));

        List<ExerciseWeightProgressionResponse> result = exerciseSetRepository.getExerciseWeightProgression(exercise.getId(), user.getId());
        assertEquals(3, result.size());

        assertEquals(0, BigDecimal.valueOf(65).compareTo(result.get(0).maxWeight()));
        assertEquals(0, BigDecimal.valueOf(75).compareTo(result.get(1).maxWeight()));
        assertEquals(0, BigDecimal.valueOf(85).compareTo(result.get(2).maxWeight()));


        assertTrue(result.get(0).startedAt().isBefore(result.get(1).startedAt()));
        assertTrue(result.get(1).startedAt().isBefore(result.get(2).startedAt()));

    }

    @Test
    void shouldIgnoreUnfinishedWorkoutSessions() {
        User user = userRepository.save(new User("User", "User", "unfinished-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        Exercise exercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", user));

        WorkoutSession finishedSession = new WorkoutSession(user, null, "Finished");
        finishedSession.setStartedAt(OffsetDateTime.now().minusDays(2));
        finishedSession.setFinishedAt(OffsetDateTime.now().minusDays(2));

        WorkoutSession unfinishedSession = new WorkoutSession(user, null, "Unfinished");
        unfinishedSession.setStartedAt(OffsetDateTime.now().minusDays(1));

        workoutSessionRepository.saveAll(List.of(finishedSession, unfinishedSession));

        exerciseSetRepository.saveAll(List.of(new ExerciseSet(finishedSession, exercise, 1, 10, BigDecimal.valueOf(80)), new ExerciseSet(unfinishedSession, exercise, 1, 10, BigDecimal.valueOf(150))));

        List<ExerciseWeightProgressionResponse> result = exerciseSetRepository.getExerciseWeightProgression(exercise.getId(), user.getId());

        assertEquals(1, result.size());
        assertEquals(0, BigDecimal.valueOf(80).compareTo(result.get(0).maxWeight()));
    }

    @Test
    void shouldReturnOnlyCurrentUserProgression() {
        User firstUser = userRepository.save(new User("First", "User", "first-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        User secondUser = userRepository.save(new User("Second", "User", "second-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        Exercise firstExercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", firstUser));

        Exercise secondExercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", secondUser));

        WorkoutSession firstSession = new WorkoutSession(firstUser, null, "First workout");
        firstSession.setStartedAt(OffsetDateTime.now().minusDays(2));
        firstSession.setFinishedAt(OffsetDateTime.now().minusDays(2));

        WorkoutSession secondSession = new WorkoutSession(secondUser, null, "Second workout");
        secondSession.setStartedAt(OffsetDateTime.now().minusDays(1));
        secondSession.setFinishedAt(OffsetDateTime.now().minusDays(1));

        workoutSessionRepository.saveAll(List.of(firstSession, secondSession));

        exerciseSetRepository.saveAll(List.of(new ExerciseSet(firstSession, firstExercise, 1, 10, BigDecimal.valueOf(80)), new ExerciseSet(secondSession, secondExercise, 1, 10, BigDecimal.valueOf(150))));

        List<ExerciseWeightProgressionResponse> result = exerciseSetRepository.getExerciseWeightProgression(firstExercise.getId(), firstUser.getId());

        assertEquals(1, result.size());
        assertEquals(0, BigDecimal.valueOf(80).compareTo(result.get(0).maxWeight()));
        assertEquals(firstSession.getId(), result.get(0).sessionId());
    }
}
