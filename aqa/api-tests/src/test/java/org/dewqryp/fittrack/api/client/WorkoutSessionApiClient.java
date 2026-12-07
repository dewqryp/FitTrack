package org.dewqryp.fittrack.api.client;

import io.restassured.response.Response;
import org.dewqryp.fittrack.api.factory.JwtTokenTestFactory;
import org.dewqryp.fittrack.api.specification.RequestSpecFactory;

import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.unauthorizedRequest;

public final class WorkoutSessionApiClient {
    public Response createWorkoutSession(String token, String workoutPlanId, String notes) {
        Map<String, Object> workoutSessionCreateRequest = new HashMap<>();
        workoutSessionCreateRequest.put("workoutPlanId", workoutPlanId);
        workoutSessionCreateRequest.put("notes", notes);
        return authorizedRequest(token).body(workoutSessionCreateRequest).when().post("/workout-sessions");
    }

    public Response getWorkoutSessions(String token) {
        return authorizedRequest(token).when().get("/workout-sessions");
    }

    public Response getWorkoutSession(String token, String sessionId) {
        return authorizedRequest(token).when().get("/workout-sessions/{id}", sessionId);
    }

    public Response updateWorkoutSession(String token, String sessionId, String notes) {
        Map<String, Object> workoutSessionUpdateRequest = new HashMap<>();
        workoutSessionUpdateRequest.put("notes", notes);
        return authorizedRequest(token).body(workoutSessionUpdateRequest).when().put("/workout-sessions/{id}", sessionId);
    }

    public Response getWorkoutSessionWithExpiredToken(){
        return authorizedRequest(JwtTokenTestFactory.createExpiredJHwtToken()).when().get("/workout-sessions");
    }

    public Response getWorkoutSessionWithInvalidToken(){
        return authorizedRequest("wrong,jwt.token").when().get("/workout-sessions");
    }

    public Response getWorkoutSessionWithoutAuth(){
        return unauthorizedRequest().when().get("/workout-sessions");
    }

    public Response finishWorkoutSession(String token, String sessionId) {
        return authorizedRequest(token).when().post("/workout-sessions/{id}/finish", sessionId);
    }
}
