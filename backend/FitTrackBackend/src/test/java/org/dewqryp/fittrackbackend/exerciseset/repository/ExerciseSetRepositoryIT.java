package org.dewqryp.fittrackbackend.exerciseset.repository;

import org.dewqryp.fittrackbackend.exercise.entity.Exercise;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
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
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
public class ExerciseSetRepositoryIT {
    @Autowired
    private ExerciseSetRepository exerciseSetRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;
    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withUsername("test")
            .withPassword("test")
            .withDatabaseName("fittrack-test");
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @Test
    void shouldSaveExerciseSet(){
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString() +"@example.com", "password"));
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Workout Session");
        workoutSession.setStartedAt(OffsetDateTime.now());
        workoutSessionRepository.save(workoutSession);
        ExerciseSet exerciseSet = new ExerciseSet(workoutSession, exercise, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetRepository.save(exerciseSet);
        exerciseSetRepository.flush();
        ExerciseSet savedExerciseSet = exerciseSetRepository.findById(exerciseSet.getId()).orElseThrow();
        assertAll(
                () -> assertEquals(0, savedExerciseSet.getWeight().compareTo(BigDecimal.valueOf(82.5))),
                () -> assertEquals(1, savedExerciseSet.getSetNumber()),
                () -> assertEquals(12, savedExerciseSet.getReps()),
                () -> assertNotNull(savedExerciseSet.getId()),
                () -> assertEquals(exercise.getId(), savedExerciseSet.getExercise().getId()),
                () -> assertEquals(workoutSession.getId(), savedExerciseSet.getWorkoutSession().getId()),
                () -> assertNotNull(savedExerciseSet.getCreatedAt())
        );


    }

    @Test
    void shouldReturnExerciseSetsOrderedBySetNumberAsc() {
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString() +"@example.com", "password"));
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Workout Session");
        workoutSession.setStartedAt(OffsetDateTime.now());
        workoutSessionRepository.save(workoutSession);
        ExerciseSet firstExerciseSet = new ExerciseSet(workoutSession, exercise, 1, 12, BigDecimal.valueOf(82.5));
        ExerciseSet thirdExerciseSet = new ExerciseSet(workoutSession, exercise, 3, 10, BigDecimal.valueOf(82.5));
        ExerciseSet secondExerciseSet = new ExerciseSet(workoutSession, exercise, 2, 10, BigDecimal.valueOf(82.5));
        exerciseSetRepository.saveAll(List.of(firstExerciseSet, secondExerciseSet, thirdExerciseSet));
        exerciseSetRepository.flush();
        List<ExerciseSet> result = exerciseSetRepository.findAllByWorkoutSession_IdOrderBySetNumberAsc(workoutSession.getId());
        assertAll(
                () -> assertEquals(3, result.size()),
                () -> assertEquals(1, result.get(0).getSetNumber()),
                () -> assertEquals(2, result.get(1).getSetNumber()),
                () -> assertEquals(3, result.get(2).getSetNumber())

        );
    }

    @Test
    void shouldReturnOnlyExerciseSetsForRequestedWorkoutSession(){
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString() +"@example.com", "password"));
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        WorkoutSession firstWorkoutSession = new WorkoutSession(user, null, "Workout Session");
        firstWorkoutSession.setStartedAt(OffsetDateTime.now());
        WorkoutSession secondWorkoutSession = new WorkoutSession(user, null, "Workout Session");
        secondWorkoutSession.setStartedAt(OffsetDateTime.now());
        workoutSessionRepository.saveAll(List.of(firstWorkoutSession, secondWorkoutSession));
        ExerciseSet firstExerciseSet = new ExerciseSet(firstWorkoutSession, exercise, 1, 12, BigDecimal.valueOf(82.5));
        ExerciseSet thirdExerciseSet = new ExerciseSet(firstWorkoutSession, exercise, 3, 10, BigDecimal.valueOf(82.5));
        ExerciseSet secondExerciseSet = new ExerciseSet(secondWorkoutSession, exercise, 2, 10, BigDecimal.valueOf(82.5));
        exerciseSetRepository.saveAll(List.of(firstExerciseSet, thirdExerciseSet, secondExerciseSet));
        exerciseSetRepository.flush();
        List<ExerciseSet> result = exerciseSetRepository.findAllByWorkoutSession_IdOrderBySetNumberAsc(firstWorkoutSession.getId());
        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertEquals(firstWorkoutSession.getId(), result.get(0).getWorkoutSession().getId()),
                () -> assertEquals(firstWorkoutSession.getId(), result.get(1).getWorkoutSession().getId()),
                () -> assertEquals(1, result.get(0).getSetNumber()),
                () -> assertEquals(3, result.get(1).getSetNumber())
        );

    }
    @Test
    void shouldCalculateTotalVolumeForWorkoutSession() {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        WorkoutSession session = new WorkoutSession(user, null, "Volume test");
        session.setStartedAt(OffsetDateTime.now());
        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", user));

        exerciseSetRepository.saveAll(List.of(new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(80)), new ExerciseSet(savedSession, exercise, 2, 10, BigDecimal.valueOf(80)), new ExerciseSet(savedSession, exercise, 3, 8, BigDecimal.valueOf(85))));

        exerciseSetRepository.flush();

        BigDecimal totalVolume = exerciseSetRepository.calculateTotalVolume(savedSession.getId(), user.getId());

        assertEquals(0, BigDecimal.valueOf(2440).compareTo(totalVolume));
    }

    @Test
    void shouldReturnZeroWhenWorkoutSessionHasNoExerciseSets() {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));


        WorkoutSession session = new WorkoutSession(user, null, "Empty workout");
        session.setStartedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        BigDecimal totalVolume = exerciseSetRepository.calculateTotalVolume(savedSession.getId(), user.getId());

        assertEquals(0, BigDecimal.ZERO.compareTo(totalVolume));
    }

    @Test
    void shouldReturnZeroWhenCalculatingAnotherUsersWorkoutVolume() {
        User owner = userRepository.save(new User("Owner", "User", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        User anotherUser = userRepository.save(new User("Another", "User", "another-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        WorkoutSession session = new WorkoutSession(owner, null, "Owner workout");
        session.setStartedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(new Exercise("Bench Press", "Description", "Chest", "Barbell", owner));

        exerciseSetRepository.save(new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(80)));

        exerciseSetRepository.flush();

        BigDecimal totalVolume = exerciseSetRepository.calculateTotalVolume(savedSession.getId(), anotherUser.getId());

        assertEquals(0, BigDecimal.ZERO.compareTo(totalVolume));
    }
}
