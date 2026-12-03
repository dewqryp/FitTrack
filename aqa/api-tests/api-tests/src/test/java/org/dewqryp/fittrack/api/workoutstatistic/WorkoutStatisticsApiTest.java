package org.dewqryp.fittrack.api.workoutstatistic;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.factory.TestDataFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class WorkoutStatisticsApiTest extends BaseTest {
    @Test
    void shouldGetWorkoutSessionVolume(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));

        given().header("Authorization", "Bearer " + token).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(200)
                .body("sessionId", equalTo(workoutSessionId))
                .body("totalVolume", equalTo(1840f));
    }

    @Test
    void shouldNotGetSomeoneElseWorkoutSessionVolume(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        String exerciseId = given().header("Authorization", "Bearer " + firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(80));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        given().header("Authorization", "Bearer " + secondToken).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + firstToken).when().get("/statistics/workout-sessions/{sessionId}/volume", workoutSessionId)
                .then().statusCode(200)
                .body("totalVolume", equalTo(1960f));

    }

    @Test
    void shouldGetExerciseWeightProgression(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 3, 10, BigDecimal.valueOf(120));
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", workoutSessionId).then().statusCode(200);
        given().header("Authorization", "Bearer " + token).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("maxWeight", hasItem(120f))
                .body("sessionId", everyItem(equalTo(workoutSessionId)));
    }

    @Test
    void shouldNotGetSomeoneElseExerciseWeightProgression(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        String exerciseId = given().header("Authorization", "Bearer " + firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(70));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 2, 10, BigDecimal.valueOf(100));
        TestDataFactory.createExerciseSet(firstToken, workoutSessionId, exerciseId, 3, 10, BigDecimal.valueOf(120));



        given().header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions/{id}/finish", workoutSessionId).then().statusCode(200);
        given().header("Authorization", "Bearer " + secondToken).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("$", empty());
        given().header("Authorization", "Bearer " + firstToken).when().get("/statistics/exercises/{exerciseId}/weight-progression", exerciseId)
                .then().statusCode(200)
                .body("maxWeight", hasItem(120f))
                .body("sessionId", everyItem(equalTo(workoutSessionId)));
    }

}
