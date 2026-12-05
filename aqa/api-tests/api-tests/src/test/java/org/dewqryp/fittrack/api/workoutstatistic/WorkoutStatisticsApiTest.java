package org.dewqryp.fittrack.api.workoutstatistic;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;


import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;

@Feature("Workout Statistics")
@Story("Workout Statistics Management")
public class WorkoutStatisticsApiTest extends BaseTest {
    @Test
    @DisplayName("Gets volume of workout session successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldGetWorkoutSessionVolume(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));

        authorizedRequest(token).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(200)
                .body("sessionId", equalTo(workoutSessionId))
                .body("totalVolume", equalTo(1840f));
    }

    @Test
    @DisplayName("User cannot get another user's workout session volume")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseWorkoutSessionVolume(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        String exerciseId = authorizedRequest(firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(80));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        authorizedRequest(secondToken).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(404);
        authorizedRequest(firstToken).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(200)
                .body("totalVolume", equalTo(1960f));

    }

    @Test
    @DisplayName("Gets weight progression of exercise successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldGetExerciseWeightProgression(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 3, 10, BigDecimal.valueOf(120));
        authorizedRequest(token).when().post("/workout-sessions/{id}/finish", workoutSessionId).then().statusCode(200);
        authorizedRequest(token).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("maxWeight", hasItem(120f))
                .body("sessionId", everyItem(equalTo(workoutSessionId)));
    }

    @Test
    @DisplayName("User cannot get another user's weight progression")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseExerciseWeightProgression(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        String exerciseId = authorizedRequest(firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 3, 10, BigDecimal.valueOf(120));

        authorizedRequest(firstToken).when().post("/workout-sessions/{id}/finish", workoutSessionId).then().statusCode(200);
        authorizedRequest(secondToken).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("$", empty());
        authorizedRequest(firstToken).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("maxWeight", hasItem(120f))
                .body("sessionId", everyItem(equalTo(workoutSessionId)));
    }

}
