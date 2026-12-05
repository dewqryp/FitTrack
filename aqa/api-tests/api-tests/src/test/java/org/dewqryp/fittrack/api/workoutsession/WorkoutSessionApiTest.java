package org.dewqryp.fittrack.api.workoutsession;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;
@Feature("Workout Sessions")
@Story("Workout Session Management")
public class WorkoutSessionApiTest extends BaseTest {
    @Test
    @DisplayName("Creates workout session successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        authorizedRequest(token).contentType(ContentType.JSON).body(workoutSessionMap).when().post("/workout-sessions")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("notes", equalTo("Notes"));

    }

    @Test
    @DisplayName("Gets all workout sessions successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutSessions(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        authorizedRequest(token)
                .when()
                .get("/workout-sessions")
                .then()
                .statusCode(200)
                .body("id", hasItem(sessionId))
                .body("workoutPlanId", hasItem(planId))
                .body("notes", hasItem("Notes"));
    }

    @Test
    @DisplayName("Gets workout session by id successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutSessionById(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        authorizedRequest(token)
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
    @DisplayName("Updates workout session by id successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldUpdateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        Map<String,Object> workoutSessionUpdateRequest = new HashMap<>();
        workoutSessionUpdateRequest.put("notes", "Updated notes");
        authorizedRequest(token).contentType(ContentType.JSON).body(workoutSessionUpdateRequest).when().put("/workout-sessions/{id}", sessionId)
                .then().statusCode(200).body("notes", equalTo("Updated notes"))
                .body("id", equalTo(sessionId))
                .body("workoutPlanId", equalTo(planId))
                .body("startedAt", notNullValue());
    }

    @Test
    @DisplayName("Finishes workout session successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldFinishWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        authorizedRequest(token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue())
                .body("startedAt", notNullValue())
                .body("id", equalTo(sessionId))
                .body("workoutPlanId", equalTo(planId))
                .body("notes", equalTo("Notes"));
       authorizedRequest(token).when().get("/workout-sessions/{id}", sessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue());
    }
    @Test
    @DisplayName("User cannot finish workout session that already finished")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotFinishAlreadyFinishedWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        authorizedRequest(token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(200).body("finishedAt", notNullValue());

        authorizedRequest(token).when().post("/workout-sessions/{id}/finish", sessionId)
                .then().statusCode(409);


    }

    @Test
    @DisplayName("User cannot retrieve another user's workout session")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        authorizedRequest(secondToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update another user's workout session")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotUpdateSomeoneElseWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        Map<String,Object> workoutSessionUpdateRequestMap = new HashMap<>();
        workoutSessionUpdateRequestMap.put("notes", "Updated notes");
        authorizedRequest(secondToken).contentType(ContentType.JSON).body(workoutSessionUpdateRequestMap).when().put("/workout-sessions/{id}", workoutSessionId)
                .then().statusCode(404);
        authorizedRequest(firstToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(200)
                .body("notes", equalTo("Notes"));
    }

}
