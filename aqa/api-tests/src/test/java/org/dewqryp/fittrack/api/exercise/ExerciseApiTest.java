
package org.dewqryp.fittrack.api.exercise;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.ExerciseApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;

@Feature("Exercises")
@Story("Exercise Management")
public class ExerciseApiTest extends BaseTest {

    private final ExerciseApiClient exerciseApiClient = new ExerciseApiClient();

    private final List<CreatedExercise> createdExercises = new ArrayList<>();

    private record CreatedExercise(String token, String id) {
    }

    private Response createAndTrack(String token, String name, String description, String muscleGroup, String equipment) {
        Response response = exerciseApiClient.createExercise(token, name, description, muscleGroup, equipment);
        response.then().statusCode(201);
        String exerciseId = response.jsonPath().getString("id");
        createdExercises.add(new CreatedExercise(token, exerciseId));
        return response;
    }

    @AfterEach
    void cleanupCreatedExercises() {
        for (CreatedExercise exercise : createdExercises) {
            int statusCode = exerciseApiClient.deleteExercise(exercise.token(), exercise.id()).statusCode();
            if (statusCode != 204 && statusCode != 404) {
                throw new AssertionError("Failed to clean up exercise " + exercise.id() + ". HTTP status: " + statusCode);
            }
        }
        createdExercises.clear();
    }

    @Test
    @DisplayName("Enforces role-based access when creating exercise")
    void shouldEnforceRoleBasedAccessWhenCreatingExercise() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");

        exerciseApiClient.createExercise(userToken, "User", "User", "User", "User").then().statusCode(403);

        createAndTrack(trainerToken, "Trainer", "Trainer", "Trainer", "Trainer");

        createAndTrack(adminToken, "Admin", "Admin", "Admin", "Admin");
    }

    @Test
    @DisplayName("Trainer cannot create exercise without name")
    void shouldNotCreateExerciseWithoutName() {
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");

        exerciseApiClient.createExercise(trainerToken, null, "Trainer", "Trainer", "Trainer").then().statusCode(400);
    }

    @Test
    @DisplayName("Trainer cannot create exercise without required fields")
    void shouldNotCreateExerciseWithoutRequiredFields() {
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");

        exerciseApiClient.createExercise(trainerToken, null, null, null, null).then().statusCode(400);
    }

    @Test
    @DisplayName("Returns 404 when exercise does not exist")
    void shouldReturn404WhenExerciseDoesNotExist() {
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String nonExistentId = UUID.randomUUID().toString();

        exerciseApiClient.getExercise(trainerToken, nonExistentId).then().statusCode(404);
    }

    @Test
    @DisplayName("Returns 404 when deleting non-existent exercise")
    void shouldReturn404WhenDeletingNonExistentExercise() {
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String nonExistentId = UUID.randomUUID().toString();

        exerciseApiClient.deleteExercise(trainerToken, nonExistentId).then().statusCode(404);
    }

    @Test
    @DisplayName("Trainer can create exercise without optional equipment")
    void shouldCreateExerciseWithoutOptionalEquipment() {
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");

        createAndTrack(trainerToken, "Trainer", "Trainer", "Trainer", null).then()
                .statusCode(201).body("equipment", nullValue());
    }

    @Test
    @DisplayName("Enforces role-based access when updating exercise")
    void shouldEnforceRoleBasedAccessWhenUpdatingExercise() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");

        String trainerExerciseId = createAndTrack(trainerToken, "Trainer Exercise", "Description", "Chest", "Barbell").jsonPath().getString("id");

        String adminExerciseId = createAndTrack(adminToken, "Admin Exercise", "Description", "Back", "Dumbbell").jsonPath().getString("id");

        exerciseApiClient.updateExercise(userToken, trainerExerciseId, "Updated Exercise", "Updated", "Chest", "Barbell").then().statusCode(403);

        exerciseApiClient.updateExercise(trainerToken, trainerExerciseId, "Updated Trainer Exercise", "Updated", "Chest", "Barbell").then().statusCode(200);

        exerciseApiClient.updateExercise(adminToken, adminExerciseId, "Updated Admin Exercise", "Updated", "Back", "Dumbbell").then().statusCode(200);
    }

    @Test
    @DisplayName("Enforces role-based access when deleting exercise")
    void shouldEnforceRoleBasedAccessWhenDeletingExercise() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");

        String trainerExerciseId = createAndTrack(trainerToken, "Trainer Exercise", "Description", "Chest", "Barbell").jsonPath().getString("id");

        String adminExerciseId = createAndTrack(adminToken, "Admin Exercise", "Description", "Back", "Dumbbell").jsonPath().getString("id");

        exerciseApiClient.deleteExercise(userToken, trainerExerciseId).then().statusCode(403);

        exerciseApiClient.deleteExercise(trainerToken, trainerExerciseId).then().statusCode(204);

        exerciseApiClient.deleteExercise(adminToken, adminExerciseId).then().statusCode(204);
    }

    @Test
    @DisplayName("Returns 401 for requests without authentication")
    void shouldReturn401WhenRequestHasNoToken() {
        exerciseApiClient.getExercisesWithoutAuth().then().statusCode(401);

        exerciseApiClient.createExerciseWithoutAuth("Test", "Test", "Test", "Test").then().statusCode(401);
    }

    @Test
    @DisplayName("Returns 401 with invalid access token")
    void shouldReturn401WhenAccessTokenIsInvalid() {
        exerciseApiClient.getExercisesWithInvalidToken().then().statusCode(401);
    }

    @Test
    @DisplayName("Returns 401 with expired access token")
    void shouldReturn401WhenAccessTokenIsExpired() {
        exerciseApiClient.getExerciseWithExpiredToken().then().statusCode(401);
    }
}
