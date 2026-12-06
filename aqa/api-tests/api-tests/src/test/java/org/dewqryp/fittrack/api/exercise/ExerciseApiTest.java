package org.dewqryp.fittrack.api.exercise;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.ExerciseApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("Exercises")
@Story("Exercise Management")
public class ExerciseApiTest extends BaseTest {
    private final ExerciseApiClient exerciseApiClient = new ExerciseApiClient();

    @Test
    @DisplayName("Creates exercise with trainer and admin role")
    void shouldEnforceRoleBasedAccessWhenCreatingExercise(){
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");
        exerciseApiClient.createExercise(userToken, "User", "User", "User", "User").then().statusCode(403);
        exerciseApiClient.createExercise(trainerToken, "Trainer", "Trainer", "Trainer", "Trainer").then().statusCode(201);
        exerciseApiClient.createExercise(adminToken, "Admin", "Admin", "Admin", "Admin").then().statusCode(201);
    }

    @Test
    @DisplayName("Enforces role-based access when updating exercise")
    void shouldEnforceRoleBasedAccessWhenUpdatingExercise() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");

        String trainerExerciseId = exerciseApiClient.createExercise(trainerToken, "Trainer Exercise", "Description", "Chest", "Barbell")
                .then().statusCode(201).extract().path("id");

        String adminExerciseId = exerciseApiClient.createExercise(adminToken, "Admin Exercise", "Description", "Back", "Dumbbell")
                .then().statusCode(201).extract().path("id");

        exerciseApiClient.updateExercise(userToken, trainerExerciseId, "Updated Exercise", "Updated", "Chest", "Barbell")
                .then().statusCode(403);

        exerciseApiClient.updateExercise(trainerToken, trainerExerciseId, "Updated Trainer Exercise", "Updated", "Chest", "Barbell")
                .then().statusCode(200);

        exerciseApiClient.updateExercise(adminToken, adminExerciseId, "Updated Admin Exercise", "Updated", "Back", "Dumbbell")
                .then().statusCode(200);
    }

    @Test
    @DisplayName("Enforces role-based access when deleting exercise")
    void shouldEnforceRoleBasedAccessWhenDeletingExercise() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");

        String trainerExerciseId = exerciseApiClient.createExercise(trainerToken, "Trainer Exercise", "Description", "Chest", "Barbell")
                .then().statusCode(201).extract().path("id");

        String adminExerciseId = exerciseApiClient.createExercise(adminToken, "Admin Exercise", "Description", "Back", "Dumbbell")
                .then().statusCode(201).extract().path("id");

        exerciseApiClient.deleteExercise(userToken, trainerExerciseId)
                .then().statusCode(403);

        exerciseApiClient.deleteExercise(trainerToken, trainerExerciseId)
                .then().statusCode(204);

        exerciseApiClient.deleteExercise(adminToken, adminExerciseId)
                .then().statusCode(204);
    }

    @Test
    @DisplayName("Returns 401 for unauthorized request")
    void shouldReturn401WhenRequestHasNoToken(){
        exerciseApiClient.getExercisesWithoutAuth().then().statusCode(401);
        exerciseApiClient.createExerciseWithoutAuth("Test", "Test" ,"Test", "Test").then().statusCode(401);
    }

    @Test
    @DisplayName("Returns 401 with invalid access token")
    void shouldNotGetExerciseWithInvalidToken(){
        exerciseApiClient.getExercisesWithInvalidToken().then().statusCode(401);
    }
}
