package org.dewqryp.fittrack.api.exerciseset;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.ExerciseSetApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;

@Feature("Exercise Sets")
@Story("Exercise Sets Management")
public class ExerciseSetApiTest extends BaseTest {

    private final ExerciseSetApiClient exerciseSetApiClient =  new ExerciseSetApiClient();

    @Test
    @DisplayName("Creates exercise set successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        exerciseSetApiClient.createExerciseSet(token, exerciseId, workoutSessionId, 1, 12, BigDecimal.valueOf(82.5))
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());


    }

    @Test
    @DisplayName("Retrieves all exercise sets successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetExerciseSets(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12 , BigDecimal.valueOf(82.5));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.getExerciseSets(token, workoutSessionId).then()
                .body("$", hasSize(2))
                .body("id", everyItem(notNullValue()))
                .body("exerciseId", everyItem(equalTo(exerciseId)))
                .body("workoutSessionId", everyItem(equalTo(workoutSessionId)))
                .body("setNumber", hasItems(1, 2))
                .body("reps", everyItem(equalTo(12)))
                .body("weight", everyItem(equalTo(82.5F)))
                .body("createdAt", everyItem(notNullValue()));


    }

    @Test
    @DisplayName("Updates exercise set successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldUpdateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.updateExerciseSet(token, workoutSessionId, exerciseSetId, 2, 10, BigDecimal.valueOf(100f))
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(2))
                .body("reps", equalTo(10))
                .body("weight", equalTo(100f))
                .body("createdAt", notNullValue());

    }

    @Test
    @DisplayName("Delete exercise set successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldDeleteExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.deleteExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(204);
        exerciseSetApiClient.getExerciseSets(token, workoutSessionId).then().statusCode(200)
                .body("id", not(hasItem(exerciseSetId)));
        exerciseSetApiClient.deleteExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot get another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.getExerciseSet(secondToken, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }
    @Test
    @DisplayName("User cannot update another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotUpdateSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.updateExerciseSet(secondToken, workoutSessionId, exerciseSetId, 2, 2, BigDecimal.valueOf(12.5))
                .then().statusCode(404);
        exerciseSetApiClient.getExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("User cannot delete another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotDeleteSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.deleteExerciseSet(secondToken, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        exerciseSetApiClient.getExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }

}
