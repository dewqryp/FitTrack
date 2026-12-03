package org.dewqryp.fittrack.api.exerciseset;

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

public class ExerciseSetApiTest extends BaseTest {
    @Test
    void shouldCreateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> exerciseSetCreateRequest = new HashMap<>();
        exerciseSetCreateRequest.put("exerciseId", exerciseId);
        exerciseSetCreateRequest.put("setNumber", 1);
        exerciseSetCreateRequest.put("reps", 12);
        exerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        given().contentType(ContentType.JSON).body(exerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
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
    void shouldGetExerciseSets(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12 , BigDecimal.valueOf(82.5));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 12, BigDecimal.valueOf(82.5));
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets", workoutSessionId).then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("exerciseId", everyItem(equalTo(exerciseId)))
                .body("workoutSessionId", everyItem(equalTo(workoutSessionId)))
                .body("[0].setNumber", equalTo(1))
                .body("[1].setNumber", equalTo(2))
                .body("reps", everyItem(equalTo(12)))
                .body("weight", everyItem(equalTo(82.5F)))
                .body("createdAt", everyItem(notNullValue()));


    }

    @Test
    void shouldUpdateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        Map<String,Object> exerciseSetUpdateRequest = new HashMap<>();
        exerciseSetUpdateRequest.put("setNumber", 2);
        exerciseSetUpdateRequest.put("reps", 10);
        exerciseSetUpdateRequest.put("weight", BigDecimal.valueOf(100));
        given().contentType(ContentType.JSON).body(exerciseSetUpdateRequest).header("Authorization", "Bearer " + token).when().put("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(2))
                .body("reps", equalTo(10))
                .body("weight", equalTo(100))
                .body("createdAt", notNullValue());

    }

    @Test
    void shouldDeleteExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        given().header("Authorization", "Bearer " + token).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(204);
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets", workoutSessionId).then().statusCode(200)
                .body("id", not(hasItem(exerciseSetId)));
        given().header("Authorization", "Bearer " + token).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }

    @Test
    void shouldNotGetSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        given().header("Authorization", "Bearer " + secondToken).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId).then().statusCode(404);
    }
    @Test
    void shouldNotUpdateSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        Map<String,Object> exerciseSetUpdateRequest = new HashMap<>();
        exerciseSetUpdateRequest.put("setNumber", 2);
        exerciseSetUpdateRequest.put("reps", 2);
        exerciseSetUpdateRequest.put("weight", BigDecimal.valueOf(12.5));
        given().header("Authorization", "Bearer " + secondToken).contentType(ContentType.JSON).body(exerciseSetUpdateRequest).when().put("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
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
    void shouldNotDeleteSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        given().header("Authorization", "Bearer " + secondToken).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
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
