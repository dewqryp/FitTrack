package org.dewqryp.fittrackbackend.exerciseset.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.exercise.entity.Exercise;
import org.dewqryp.fittrackbackend.exercise.repository.ExerciseRepository;
import org.dewqryp.fittrackbackend.exerciseset.dto.ExerciseSetCreateRequest;
import org.dewqryp.fittrackbackend.exerciseset.dto.ExerciseSetResponse;
import org.dewqryp.fittrackbackend.exerciseset.dto.ExerciseSetUpdateRequest;
import org.dewqryp.fittrackbackend.exerciseset.entity.ExerciseSet;
import org.dewqryp.fittrackbackend.exerciseset.exception.ExerciseSetAlreadyExistsException;
import org.dewqryp.fittrackbackend.exerciseset.repository.ExerciseSetRepository;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.dewqryp.fittrackbackend.workoutsession.entity.WorkoutSession;
import org.dewqryp.fittrackbackend.workoutsession.exceptions.WorkoutSessionIsAlreadyFinishedException;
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

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ExerciseSetServiceIT {
    @Autowired
    private ExerciseSetService exerciseSetService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private ExerciseSetRepository exerciseSetRepository;
    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;
    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack-test")
            .withUsername("fittrack")
            .withPassword("fittrack");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @Test
    void shouldCreateExerciseSet(){
        User user  = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setStartedAt(OffsetDateTime.now());
        WorkoutSession savedWorkoutSession = workoutSessionRepository.save(workoutSession);
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        ExerciseSetCreateRequest createRequest = new ExerciseSetCreateRequest(exercise.getId(), 1, 12, BigDecimal.valueOf(82.5));
        ExerciseSetResponse response = exerciseSetService.createExerciseSet(savedWorkoutSession.getId(), createRequest, user);
        exerciseSetRepository.flush();
        ExerciseSet exerciseSet = exerciseSetRepository.findById(response.id()).orElseThrow();
        assertAll(
                () -> assertEquals(0, exerciseSet.getWeight().compareTo(BigDecimal.valueOf(82.5))),
                () -> assertEquals(1, exerciseSet.getSetNumber()),
                () -> assertEquals(12, exerciseSet.getReps()),
                () -> assertEquals(response.id(), exerciseSet.getId()),
                () -> assertEquals(savedWorkoutSession.getId(), exerciseSet.getWorkoutSession().getId()),
                () -> assertEquals(exercise.getId(), exerciseSet.getExercise().getId()),
                () -> assertNotNull(exerciseSet.getCreatedAt()),
                () -> assertEquals(user.getId(), exerciseSet.getWorkoutSession().getUser().getId())

        );
    }

    @Test
    void shouldNotCreateExerciseSetWithDuplicateSetNumber() {
        User user = userRepository.save(
                new User("User", "User", "duplicate-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSetCreateRequest firstRequest =
                new ExerciseSetCreateRequest(exercise.getId(), 1, 12, BigDecimal.valueOf(80));

        ExerciseSetCreateRequest duplicateRequest =
                new ExerciseSetCreateRequest(exercise.getId(), 1, 10, BigDecimal.valueOf(85));

        exerciseSetService.createExerciseSet(session.getId(), firstRequest, user);

        WorkoutSession savedSession = workoutSessionRepository.save(session);
        UUID sessionId = savedSession.getId();

        assertThrows(
                ExerciseSetAlreadyExistsException.class,
                () -> exerciseSetService.createExerciseSet(sessionId, duplicateRequest, user)
        );

        List<ExerciseSet> sets = exerciseSetRepository
                .findAllByWorkoutSession_IdOrderBySetNumberAsc(session.getId());

        assertEquals(1, sets.size());
    }
    @Test
    void shouldNotCreateExerciseSetForFinishedWorkoutSession() {
        User user = userRepository.save(
                new User("User", "User", "finished-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now().minusHours(2));
        session.setFinishedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSetCreateRequest request =
                new ExerciseSetCreateRequest(exercise.getId(), 1, 12, BigDecimal.valueOf(80));

        WorkoutSession savedSession = workoutSessionRepository.save(session);
        UUID sessionId = savedSession.getId();

        assertThrows(
                WorkoutSessionIsAlreadyFinishedException.class,
                () -> exerciseSetService.createExerciseSet(sessionId, request, user)
        );

        assertEquals(
                0,
                exerciseSetRepository.findAllByWorkoutSession_IdOrderBySetNumberAsc(session.getId()).size()
        );
    }
    @Test
    void shouldNotCreateExerciseSetForAnotherUsersWorkoutSession() {
        User owner = userRepository.save(
                new User("Owner", "User", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        User anotherUser = userRepository.save(
                new User("Another", "User", "another-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", owner)
        );

        WorkoutSession session = new WorkoutSession(owner, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSetCreateRequest request =
                new ExerciseSetCreateRequest(exercise.getId(), 1, 12, BigDecimal.valueOf(80));

        UUID sessionId = session.getId();

        assertThrows(
                EntityNotFoundException.class,
                () -> exerciseSetService.createExerciseSet(sessionId, request, anotherUser)
        );

        assertEquals(
                0,
                exerciseSetRepository.findAllByWorkoutSession_IdOrderBySetNumberAsc(sessionId).size()
        );
    }
    @Test
    void shouldAllowSameSetNumberForDifferentExercises() {
        User user = userRepository.save(
                new User("User", "User", "different-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise firstExercise = exerciseRepository.save(
                new Exercise("Exercise 1", "Description", "Muscle", "Equipment", user)
        );

        Exercise secondExercise = exerciseRepository.save(
                new Exercise("Exercise 2", "Description", "Muscle", "Equipment", user)
        );

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        UUID sessionId = session.getId();

        ExerciseSetCreateRequest firstRequest =
                new ExerciseSetCreateRequest(firstExercise.getId(), 1, 12, BigDecimal.valueOf(80));

        ExerciseSetCreateRequest secondRequest =
                new ExerciseSetCreateRequest(secondExercise.getId(), 1, 10, BigDecimal.valueOf(60));

        exerciseSetService.createExerciseSet(sessionId, firstRequest, user);
        exerciseSetService.createExerciseSet(sessionId, secondRequest, user);

        List<ExerciseSet> sets = exerciseSetRepository
                .findAllByWorkoutSession_IdOrderBySetNumberAsc(sessionId);

        assertAll(
                () -> assertEquals(2, sets.size()),
                () -> assertEquals(1, sets.get(0).getSetNumber()),
                () -> assertEquals(1, sets.get(1).getSetNumber()),
                () -> assertNotEquals(sets.get(0).getExercise().getId(), sets.get(1).getExercise().getId())
        );
    }

    @Test
    void shouldUpdateExerciseSet(){
        User user  = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        WorkoutSession workoutSession = new WorkoutSession(user, null, "Notes");
        workoutSession.setStartedAt(OffsetDateTime.now());
        WorkoutSession savedWorkoutSession = workoutSessionRepository.save(workoutSession);
        Exercise exercise = exerciseRepository.save(new Exercise("Exercise", "Exercise", "Exercise", "Exercise", user));
        ExerciseSet exerciseSet = exerciseSetRepository.save(new ExerciseSet(savedWorkoutSession, exercise, 1, 12, BigDecimal.valueOf(82.5)));
        ExerciseSetUpdateRequest request = new ExerciseSetUpdateRequest(2, 10, BigDecimal.valueOf(100));
        exerciseSetService.updateExerciseSet(exerciseSet.getId(), savedWorkoutSession.getId(), request, user);
        ExerciseSet updatedExerciseSet = exerciseSetRepository.findById(exerciseSet.getId()).orElseThrow();
        assertAll(
                () -> assertEquals(exerciseSet.getId(),updatedExerciseSet.getId()),
                () -> assertEquals(exerciseSet.getExercise().getId(),updatedExerciseSet.getExercise().getId()),
                () -> assertEquals(exerciseSet.getWorkoutSession().getId(),updatedExerciseSet.getWorkoutSession().getId()),
                () -> assertEquals(request.setNumber(),updatedExerciseSet.getSetNumber()),
                () -> assertEquals(request.weight(),updatedExerciseSet.getWeight()),
                () -> assertEquals(request.reps(),updatedExerciseSet.getReps()),
                () -> assertEquals(exerciseSet.getCreatedAt(),updatedExerciseSet.getCreatedAt())
        );
    }

    @Test
    void shouldNotUpdateNonExistingExerciseSet() {
        User user = userRepository.save(
                new User("User", "User", "missing-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        UUID sessionId = UUID.randomUUID();
        UUID setId = UUID.randomUUID();

        ExerciseSetUpdateRequest request =
                new ExerciseSetUpdateRequest(2, 10, BigDecimal.valueOf(100));

        assertThrows(
                EntityNotFoundException.class,
                () -> exerciseSetService.updateExerciseSet(setId, sessionId, request, user)
        );

        assertTrue(exerciseSetRepository.findById(setId).isEmpty());
    }

    @Test
    void shouldNotUpdateExerciseSetOwnedByAnotherUser() {
        User owner = userRepository.save(
                new User("Owner", "User", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        User anotherUser = userRepository.save(
                new User("Another", "User", "another-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", owner)
        );

        WorkoutSession session = new WorkoutSession(owner, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSet exerciseSet = exerciseSetRepository.save(
                new ExerciseSet(session, exercise, 1, 8, BigDecimal.valueOf(80))
        );

        ExerciseSetUpdateRequest request =
                new ExerciseSetUpdateRequest(2, 12, BigDecimal.valueOf(100));

        UUID sessionId = session.getId();
        UUID setId = exerciseSet.getId();

        assertThrows(
                EntityNotFoundException.class,
                () -> exerciseSetService.updateExerciseSet(setId, sessionId, request, anotherUser)
        );

        ExerciseSet unchanged = exerciseSetRepository.findById(setId).orElseThrow();

        assertAll(
                () -> assertEquals(1, unchanged.getSetNumber()),
                () -> assertEquals(8, unchanged.getReps()),
                () -> assertEquals(0, BigDecimal.valueOf(80).compareTo(unchanged.getWeight()))
        );
    }

    @Test
    void shouldNotUpdateExerciseSetWhenWorkoutSessionIsFinished() {
        User user = userRepository.save(
                new User("User", "User", "finished-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now().minusHours(2));
        session.setFinishedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSet exerciseSet = exerciseSetRepository.save(
                new ExerciseSet(session, exercise, 1, 8, BigDecimal.valueOf(80))
        );

        ExerciseSetUpdateRequest request =
                new ExerciseSetUpdateRequest(2, 12, BigDecimal.valueOf(100));

        UUID sessionId = session.getId();
        UUID setId = exerciseSet.getId();

        assertThrows(
                WorkoutSessionIsAlreadyFinishedException.class,
                () -> exerciseSetService.updateExerciseSet(setId, sessionId, request, user)
        );

        ExerciseSet unchanged = exerciseSetRepository.findById(setId).orElseThrow();

        assertAll(
                () -> assertEquals(1, unchanged.getSetNumber()),
                () -> assertEquals(8, unchanged.getReps()),
                () -> assertEquals(0, BigDecimal.valueOf(80).compareTo(unchanged.getWeight()))
        );
    }

    @Test
    void shouldNotUpdateExerciseSetWhenSetNumberAlreadyExists() {
        User user = userRepository.save(
                new User("User", "User", "duplicate-" + UUID.randomUUID() + "@example.com", "hashed-password")
        );

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session = workoutSessionRepository.save(session);

        ExerciseSet firstSet = exerciseSetRepository.save(
                new ExerciseSet(session, exercise, 1, 8, BigDecimal.valueOf(80))
        );

        ExerciseSet secondSet = exerciseSetRepository.save(
                new ExerciseSet(session, exercise, 2, 10, BigDecimal.valueOf(85))
        );

        ExerciseSetUpdateRequest request =
                new ExerciseSetUpdateRequest(1, 12, BigDecimal.valueOf(100));

        UUID sessionId = session.getId();
        UUID setId = secondSet.getId();

        assertThrows(
                ExerciseSetAlreadyExistsException.class,
                () -> exerciseSetService.updateExerciseSet(setId, sessionId, request, user)
        );

        ExerciseSet unchanged = exerciseSetRepository.findById(setId).orElseThrow();

        assertAll(
                () -> assertEquals(2, unchanged.getSetNumber()),
                () -> assertEquals(10, unchanged.getReps()),
                () -> assertEquals(0, BigDecimal.valueOf(85).compareTo(unchanged.getWeight()))
        );
    }

    @Test
    void shouldDeleteExerciseSet() {
        User user = userRepository.save(new User(
                "User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"
        ));

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        ExerciseSet exerciseSet = exerciseSetRepository.save(
                new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(82.5))
        );

        UUID setId = exerciseSet.getId();

        exerciseSetService.deleteExerciseSet(setId, savedSession.getId(), user);

        assertTrue(exerciseSetRepository.findById(setId).isEmpty());
    }

    @Test
    void shouldNotDeleteNonExistingExerciseSet() {
        User user = userRepository.save(new User(
                "User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"
        ));

        UUID sessionId = UUID.randomUUID();
        UUID setId = UUID.randomUUID();

        assertThrows(
                EntityNotFoundException.class,
                () -> exerciseSetService.deleteExerciseSet(setId, sessionId, user)
        );

        assertTrue(exerciseSetRepository.findById(setId).isEmpty());
    }

    @Test
    void shouldNotDeleteExerciseSetOwnedByAnotherUser() {
        User owner = userRepository.save(new User(
                "Owner", "Owner", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password"
        ));
        User anotherUser = userRepository.save(new User(
                "Another", "User", "another-" + UUID.randomUUID() + "@example.com", "hashed-password"
        ));

        WorkoutSession session = new WorkoutSession(owner, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", owner)
        );

        ExerciseSet exerciseSet = exerciseSetRepository.save(
                new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(82.5))
        );

        UUID setId = exerciseSet.getId();

        assertThrows(
                EntityNotFoundException.class,
                () -> exerciseSetService.deleteExerciseSet(setId, savedSession.getId(), anotherUser)
        );

        assertTrue(exerciseSetRepository.findById(setId).isPresent());
    }

    @Test
    void shouldNotDeleteExerciseSetWhenWorkoutSessionIsFinished() {
        User user = userRepository.save(new User(
                "User", "User",
                "user-" + UUID.randomUUID() + "@example.com",
                "hashed-password"
        ));

        WorkoutSession session = new WorkoutSession(user, null, "Notes");
        session.setStartedAt(OffsetDateTime.now());
        session.setFinishedAt(OffsetDateTime.now());

        WorkoutSession savedSession = workoutSessionRepository.save(session);

        Exercise exercise = exerciseRepository.save(
                new Exercise("Exercise", "Description", "Muscle", "Equipment", user)
        );

        ExerciseSet exerciseSet = exerciseSetRepository.save(
                new ExerciseSet(savedSession, exercise, 1, 12, BigDecimal.valueOf(82.5))
        );

        UUID setId = exerciseSet.getId();

        assertThrows(
                WorkoutSessionIsAlreadyFinishedException.class,
                () -> exerciseSetService.deleteExerciseSet(
                        setId, savedSession.getId(), user
                )
        );

        assertTrue(exerciseSetRepository.findById(setId).isPresent());
    }
}
