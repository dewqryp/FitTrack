package org.dewqryp.fittrack.api.workoutsession;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.WorkoutSessionApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.util.UUID;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.unauthorizedRequest;
import static org.hamcrest.Matchers.*;
@Feature("Workout Sessions")
@Story("Workout Session Management")
public class WorkoutSessionApiTest extends BaseTest {

    private final WorkoutSessionApiClient workoutSessionApiClient =  new WorkoutSessionApiClient();

    @Test
    @DisplayName("Creates workout session successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        workoutSessionApiClient.createWorkoutSession(token, workoutPlanId, "Notes")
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
        workoutSessionApiClient.getWorkoutSessions(token)
                .then().statusCode(200).body("id", hasItem(sessionId)).body("workoutPlanId", hasItem(planId))
                .body("notes", hasItem("Notes"));
    }

    @Test
    @DisplayName("User cannot get another user's workout session")
    void shouldNotGetAnotherUserWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        workoutSessionApiClient.createWorkoutSession(firstToken, workoutPlanId, "First");
        String secondWorkoutPlanId = TestDataFactory.createWorkoutPlan(secondToken);
        workoutSessionApiClient.createWorkoutSession(secondToken, secondWorkoutPlanId, "Second");
        workoutSessionApiClient.getWorkoutSessions(firstToken).then().statusCode(200).body("$", hasSize(1))
                .body("workoutPlanId", hasItem(workoutPlanId))
                .body("notes", hasItem("First"));
    }

    @Test
    @DisplayName("User cannot get non-existent workout session")
    void shouldNotGetNonExistentWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        workoutSessionApiClient.getWorkoutSession(firstToken, UUID.randomUUID().toString()).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update non-existent workout session")
    void shouldNotUpdateNonExistentWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        workoutSessionApiClient.updateWorkoutSession(firstToken, UUID.randomUUID().toString(), "Updated").then().statusCode(404);

    }



    @Test
    @DisplayName("Cannot create workout session with non-existent workout plan")
    void shouldNotCreateSessionWithNonExistentWorkoutPlan() {
        String token = TestDataFactory.createUserAndGetToken();

        workoutSessionApiClient.createWorkoutSession(token, UUID.randomUUID().toString(), "Notes").then().statusCode(404);
    }

    @Test
    @DisplayName("Cannot get workout sessions without authentication")
    void shouldNotGetWorkoutSessionsWithoutAuth() {
        workoutSessionApiClient.getWorkoutSessionWithoutAuth().then().statusCode(401);
    }

    @Test
    @DisplayName("Cannot get workout sessions with invalid JWT")
    void shouldNotGetWorkoutSessionsWithInvalidToken() {
        workoutSessionApiClient.getWorkoutSessionWithInvalidToken()
                .then().statusCode(401);
    }

    @Test
    @DisplayName("Workout session remains unchanged after update by another user")
    void shouldNotModifyAnotherUserWorkoutSession() {
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();

        String planId = TestDataFactory.createWorkoutPlan(firstToken);
        String sessionId = TestDataFactory.createWorkoutSession(firstToken, planId);

        workoutSessionApiClient.updateWorkoutSession(secondToken, sessionId, "Hacked notes").then().statusCode(404);

        workoutSessionApiClient.getWorkoutSession(firstToken, sessionId).then().statusCode(200)
                .body("notes", equalTo("Notes"));
    }

    @Test
    @DisplayName("User cannot finish non-existent workout session")
    void shouldNotFinishNonExistentWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        workoutSessionApiClient.finishWorkoutSession(firstToken, UUID.randomUUID().toString()).then().statusCode(404);
    }

    @Test
    @DisplayName("Gets workout session by id successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutSessionById(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        workoutSessionApiClient.getWorkoutSession(token, sessionId)
                .then().statusCode(200).body("startedAt", notNullValue()).body("finishedAt", nullValue())
                .body("workoutPlanId", equalTo(planId)).body("notes", equalTo("Notes"));
    }

    @Test
    @DisplayName("Updates workout session by id successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldUpdateWorkoutSession(){
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        workoutSessionApiClient.updateWorkoutSession(token, sessionId, "Updated notes")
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
        workoutSessionApiClient.finishWorkoutSession(token, sessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue())
                .body("startedAt", notNullValue())
                .body("id", equalTo(sessionId))
                .body("workoutPlanId", equalTo(planId))
                .body("notes", equalTo("Notes"));
        workoutSessionApiClient.getWorkoutSession(token, sessionId)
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

        workoutSessionApiClient.finishWorkoutSession(token, sessionId)
                .then().statusCode(200).body("finishedAt", notNullValue());

        workoutSessionApiClient.finishWorkoutSession(token, sessionId)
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
        workoutSessionApiClient.getWorkoutSession(secondToken, workoutSessionId)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update another user's workout session")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotUpdateSomeoneElseWorkoutSession(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(firstToken);
        String workoutSessionId = TestDataFactory.createWorkoutSession(firstToken, workoutPlanId);
        workoutSessionApiClient.updateWorkoutSession(secondToken, workoutSessionId, "Updated notes")
                .then().statusCode(404);
        workoutSessionApiClient.getWorkoutSession(firstToken, workoutSessionId).then().statusCode(200)
                .body("notes", equalTo("Notes"));
    }

}
