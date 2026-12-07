package org.dewqryp.fittrack.api.workoutplan;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.WorkoutPlanApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;


import java.util.UUID;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
@Feature("Workout Plans")
@Story("Workout Plan CRUD")
public class WorkoutPlanApiTest extends BaseTest {
    private final WorkoutPlanApiClient workoutPlanApiClient =  new WorkoutPlanApiClient();
    @Test
    @DisplayName("Creates workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.createWorkoutPlan(token, "WorkoutPlan", "This is a test workout plan")
                .then().statusCode(201).body("id", notNullValue()).body("ownerId", notNullValue()).body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("User cannot create workout plan without name")
    void shouldNotCreateWorkoutPlanWithoutName(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.createWorkoutPlan(token, null, "This is a test workout plan").then().statusCode(400);
    }

    @Test
    @DisplayName("User cannot create workout plan without necessary fields")
    void shouldNotCreateWorkoutPlanWithoutNeccessaryFields(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.createWorkoutPlan(token, null, null).then().statusCode(400);
    }

    @Test
    @DisplayName("User cannot get non-existent workout plan")
    void shouldNotGetNonExistentWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.getWorkoutPlan(token, UUID.randomUUID().toString()).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update non-existent workout plan")
    void shouldNotUpdateNonExistentWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.updateWorkoutPlan(token, UUID.randomUUID().toString(), "Workout Plan", "This is a test workout plan").then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot delete non-existent workout plan")
    void shouldNotDeleteNonExistentWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        workoutPlanApiClient.deleteWorkoutPlan(token, UUID.randomUUID().toString()).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update another user's workout plan")
    void shouldNotUpdateAnotherUserWorkoutPlan(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String id = workoutPlanApiClient.createWorkoutPlan(firstToken, "Workout Plan", "This is a test workout plan").then().statusCode(201).extract().path("id");
        workoutPlanApiClient.updateWorkoutPlan(secondToken, id, "Updated", "Updated").then().statusCode(404);
        workoutPlanApiClient.getWorkoutPlan(firstToken, id).then().statusCode(200)
                .body("name", equalTo("Workout Plan"))
                .body("description", equalTo("This is a test workout plan"));
    }

    @Test
    @DisplayName("User cannot delete another user's workout plan")
    void shouldNotDeleteAnotherUserWorkoutPlan(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String id = workoutPlanApiClient.createWorkoutPlan(firstToken, "Workout Plan", "This is a test workout plan").then().statusCode(201).extract().path("id");
        workoutPlanApiClient.deleteWorkoutPlan(secondToken, id).then().statusCode(404);
        workoutPlanApiClient.getWorkoutPlan(firstToken, id).then().statusCode(200);
    }

    @ParameterizedTest
    @MethodSource("invalidWorkoutPlanUpdateRequests")
    @DisplayName("Cannot update workout plan with invalid required fields")
    void shouldNotUpdateWorkoutPlanWithInvalidFields(String name, String description) {
        String token = TestDataFactory.createUserAndGetToken();

        String id = workoutPlanApiClient.createWorkoutPlan(token, "Original name", "Original description")
                .then().statusCode(201).extract().path("id");

        workoutPlanApiClient.updateWorkoutPlan(token, id, name, description).then().statusCode(400);

        workoutPlanApiClient.getWorkoutPlan(token, id).then().statusCode(200)
                .body("name", equalTo("Original name"))
                .body("description", equalTo("Original description"));
    }

    static Stream<Arguments> invalidWorkoutPlanUpdateRequests() {
        return Stream.of(
                Arguments.of(null, "Updated description"),
                Arguments.of("Updated name", null),
                Arguments.of("   ", "Updated description"),
                Arguments.of("Updated name", "   ")
        );
    }

    @Test
    @DisplayName("Retrieves all workout plans")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutPlans(){
        String token = TestDataFactory.createUserAndGetToken();
        TestDataFactory.createWorkoutPlan(token);
        workoutPlanApiClient.getWorkoutPlans(token).then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("ownerId", everyItem(notNullValue()))
                .body("name", hasItem("WorkoutPlan"))
                .body("description", hasItem("This is a test workout plan"))
                .body("createdAt", everyItem(notNullValue()));

    }

    @Test
    @DisplayName("Retrieves workout plan by ID")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutPlanById(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
        workoutPlanApiClient.getWorkoutPlan(token, id).then().statusCode(200)
                .body("id", equalTo(id))
                .body("ownerId", notNullValue())
                .body("name",equalTo("WorkoutPlan"))
                .body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("Updates workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldUpdateWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
        workoutPlanApiClient.updateWorkoutPlan(token, id, "Updated WorkoutPlan", "This is updated test workout plan")
                .then().statusCode(200)
                .body("name", equalTo("Updated WorkoutPlan"))
                .body("description", equalTo("This is updated test workout plan"));
    }

    @Test
    @DisplayName("Deletes workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldDeleteWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
        workoutPlanApiClient.deleteWorkoutPlan(token, id).then().statusCode(204);
        workoutPlanApiClient.getWorkoutPlan(token, id).then().statusCode(404);
    }

}
