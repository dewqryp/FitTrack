package org.dewqryp.fittrackbackend.workoutsession.service;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.dewqryp.fittrackbackend.workoutsession.dto.WorkoutSessionCreateRequest;
import org.dewqryp.fittrackbackend.workoutsession.dto.WorkoutSessionResponse;
import org.dewqryp.fittrackbackend.workoutsession.dto.WorkoutSessionUpdateRequest;
import org.dewqryp.fittrackbackend.workoutsession.entity.WorkoutSession;
import org.dewqryp.fittrackbackend.workoutsession.exceptions.WorkoutSessionAlreadyInProgressException;
import org.dewqryp.fittrackbackend.workoutsession.exceptions.WorkoutSessionIsAlreadyFinishedException;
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

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
public class WorkoutSessionServiceIT {
    @Autowired
    private WorkoutSessionService workoutSessionService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack")
            .withUsername("test")
            .withPassword("test");
    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.password", container::getPassword);
        registry.add("spring.datasource.username", container::getUsername);
    }

    @Test
    void shouldStartWorkoutSessionWithoutWorkoutPlan(){
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString()+"@example.com", "hashed-password"));
        WorkoutSessionCreateRequest createRequest = new WorkoutSessionCreateRequest(null, "Notes");
        WorkoutSessionResponse response = workoutSessionService.startWorkoutSession(createRequest, user);
        WorkoutSession savedSession = workoutSessionRepository.findById(response.id()).orElseThrow();
        assertAll(
                () -> assertNotNull(response.id()),
                () -> assertNull(response.workoutPlanId()),
                () -> assertEquals("Notes",response.notes()),
                () -> assertNotNull(response.startedAt()),
                () -> assertNull(response.finishedAt()),
                () -> assertEquals(user.getId(), savedSession.getUser().getId()),
                () -> assertNull(savedSession.getWorkoutPlan()),
                () -> assertEquals("Notes", savedSession.getNotes()),
                () -> assertNotNull(savedSession.getStartedAt()),
                () -> assertNull(savedSession.getFinishedAt())
        );

    }

    @Test
    void shouldNotStartSecondWorkoutSessionWhenFirstIsActive(){
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString()+"@example.com", "hashed-password"));
        WorkoutSessionCreateRequest firstCreateRequest = new WorkoutSessionCreateRequest(null, "first");
        WorkoutSessionCreateRequest secondCreateRequest = new WorkoutSessionCreateRequest(null, "second");
        workoutSessionService.startWorkoutSession(firstCreateRequest, user);
        assertThrows(WorkoutSessionAlreadyInProgressException.class, ()  -> workoutSessionService.startWorkoutSession(secondCreateRequest, user));
        List<WorkoutSession> workoutSessions = workoutSessionRepository.findAllByUser_IdOrderByStartedAtDesc(user.getId());
        assertAll(
                () -> assertEquals(1, workoutSessions.size()),
                () -> assertNull(workoutSessions.getFirst().getFinishedAt()),
                () -> assertEquals("first", workoutSessions.getFirst().getNotes())
        );

    }

    @Test
    void shouldFinishWorkoutSession(){
        User user = userRepository.save(new User("User", "User", "user-"+ UUID.randomUUID().toString()+"@example.com", "hashed-password"));
        WorkoutSessionCreateRequest createRequest = new WorkoutSessionCreateRequest(null, "Notes");
        WorkoutSessionResponse startedSession = workoutSessionService.startWorkoutSession(createRequest, user);
        workoutSessionRepository.flush();
        WorkoutSession savedSession = workoutSessionRepository.findById(startedSession.id()).orElseThrow();
        WorkoutSessionResponse response = workoutSessionService.finishWorkoutSession(savedSession.getId(), user);
        assertAll(
                () -> assertNotNull(response.finishedAt()),
                () -> assertNotNull(response.startedAt()),
                () -> assertEquals(savedSession.getId(), response.id()),
                () -> assertNotNull(response.finishedAt())
        );

    }
    @Test
    void shouldNotFinishWorkoutSessionTwice() {
        User user = userRepository.save(
                new User("User", "User",
                        "user-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        WorkoutSessionResponse startedSession =
                workoutSessionService.startWorkoutSession(
                        new WorkoutSessionCreateRequest(null, "Notes"), user
                );

        WorkoutSessionResponse finishedSession =
                workoutSessionService.finishWorkoutSession(startedSession.id(), user);

        assertThrows(
                WorkoutSessionIsAlreadyFinishedException.class,
                () -> workoutSessionService.finishWorkoutSession(
                        startedSession.id(), user
                )
        );

        WorkoutSession savedSession = workoutSessionRepository
                .findById(startedSession.id())
                .orElseThrow();

        assertAll(
                () -> assertNotNull(finishedSession.finishedAt()),
                () -> assertNotNull(savedSession.getFinishedAt())
        );
    }
    @Test
    void shouldNotFinishWorkoutSessionOwnedByAnotherUser() {
        User firstUser = userRepository.save(
                new User("First", "User",
                        "first-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        User secondUser = userRepository.save(
                new User("Second", "User",
                        "second-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        WorkoutSessionResponse session =
                workoutSessionService.startWorkoutSession(
                        new WorkoutSessionCreateRequest(null, "Notes"), firstUser
                );

        assertThrows(
                EntityNotFoundException.class,
                () -> workoutSessionService.finishWorkoutSession(
                        session.id(), secondUser
                )
        );

        WorkoutSession savedSession = workoutSessionRepository
                .findById(session.id())
                .orElseThrow();

        assertNull(savedSession.getFinishedAt());
    }
    @Test
    void shouldUpdateWorkoutSessionNotes() {
        User user = userRepository.save(
                new User("User", "User",
                        "user-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        WorkoutSessionResponse startedSession =
                workoutSessionService.startWorkoutSession(
                        new WorkoutSessionCreateRequest(null, "Old notes"), user
                );

        WorkoutSessionResponse response =
                workoutSessionService.updateWorkoutSession(
                        startedSession.id(),
                        new WorkoutSessionUpdateRequest("Updated notes"),
                        user
                );

        WorkoutSession savedSession = workoutSessionRepository
                .findById(startedSession.id())
                .orElseThrow();

        assertAll(
                () -> assertEquals("Updated notes", response.notes()),
                () -> assertEquals("Updated notes", savedSession.getNotes()),
                () -> assertEquals(startedSession.id(), response.id())
        );
    }
    @Test
    void shouldNotUpdateFinishedWorkoutSession() {
        User user = userRepository.save(
                new User("User", "User",
                        "user-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        WorkoutSessionResponse startedSession =
                workoutSessionService.startWorkoutSession(
                        new WorkoutSessionCreateRequest(null, "Old notes"), user
                );

        workoutSessionService.finishWorkoutSession(startedSession.id(), user);

        assertThrows(
                WorkoutSessionIsAlreadyFinishedException.class,
                () -> workoutSessionService.updateWorkoutSession(
                        startedSession.id(),
                        new WorkoutSessionUpdateRequest("New notes"),
                        user
                )
        );

        WorkoutSession savedSession = workoutSessionRepository
                .findById(startedSession.id())
                .orElseThrow();

        assertAll(
                () -> assertEquals("Old notes", savedSession.getNotes()),
                () -> assertNotNull(savedSession.getFinishedAt())
        );
    }
    @Test
    void shouldGetOnlyCurrentUserWorkoutSessions() {
        User firstUser = userRepository.save(
                new User("First", "User",
                        "first-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        User secondUser = userRepository.save(
                new User("Second", "User",
                        "second-" + UUID.randomUUID() + "@example.com",
                        "hashed-password")
        );

        workoutSessionService.startWorkoutSession(
                new WorkoutSessionCreateRequest(null, "First session"), firstUser
        );

        workoutSessionService.startWorkoutSession(
                new WorkoutSessionCreateRequest(null, "Second session"), secondUser
        );

        List<WorkoutSessionResponse> results =
                workoutSessionService.getAllWorkoutSessions(firstUser);

        assertAll(
                () -> assertEquals(1, results.size()),
                () -> assertEquals("First session", results.getFirst().notes())
        );
    }
}
