package org.dewqryp.fittrack.api.workoutsession;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.factory.TestDataFactory;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class WorkoutSessionApiTest extends BaseTest {
    @Test
    void shouldCreateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("notes", equalTo("Notes"));

    }

    @Test
    void shouldGetWorkoutSessions(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions")
                .then()
                .statusCode(200)
                .body("id", hasItem(sessionId))
                .body("workoutPlanId", hasItem(planId))
                .body("notes", hasItem("Notes"));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions/" + sessionId)
                .then()
                .statusCode(200)
                .body("startedAt", notNullValue())
                .body("finishedAt", nullValue());
    }

    @Test
    void shouldGetWorkoutSessionById(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions/" + sessionId)
                .then()
                .statusCode(200)
                .body("startedAt", notNullValue())
                .body("finishedAt", nullValue())
                .body("workoutPlanId", equalTo(planId))
                .body("notes", equalTo("Notes"));
    }

    @Test
    void shouldUpdateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        Map<String,Object> workoutSessionUpdateRequest = new HashMap<>();
        workoutSessionUpdateRequest.put("notes", "Updated notes");
        given().contentType(ContentType.JSON).body(workoutSessionUpdateRequest).header("Authorization", "Bearer " + token).when().put("/workout-sessions/{id}", sessionId)
                .then().statusCode(200).body("notes", equalTo("Updated notes"))
                .body("id", equalTo(sessionId))
                .body("workoutPlanId", equalTo(planId))
                .body("startedAt", notNullValue());
    }

    @Test
    void shouldFinishWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue())
                .body("startedAt", notNullValue())
                .body("id", equalTo(sessionId))
                .body("workoutPlanId", equalTo(planId))
                .body("notes", equalTo("Notes"));
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{id}", sessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue());
    }
    @Test
    void shouldNotFinishAlreadyFinishedWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(200);
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(409);


    }

    @Test
    void shouldNotGetSomeoneElseWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        given().header("Authorization", "Bearer " + secondToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(404);
    }

    @Test
    void shouldNotUpdateSomeoneElseWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        Map<String,Object> workoutSessionUpdateRequestMap = new HashMap<>();
        workoutSessionUpdateRequestMap.put("notes", "Updated notes");
        given().contentType(ContentType.JSON).body(workoutSessionUpdateRequestMap).header("Authorization", "Bearer " + secondToken).when().put("/workout-sessions/{id}", workoutSessionId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + firstToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(200)
                .body("notes", equalTo("Notes"));
    }

}
