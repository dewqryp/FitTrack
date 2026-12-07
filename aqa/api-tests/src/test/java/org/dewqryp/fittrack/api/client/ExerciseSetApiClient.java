package org.dewqryp.fittrack.api.client;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.unauthorizedRequest;

public final class ExerciseSetApiClient {
    public Response createExerciseSet(String token, String exerciseId, String sessionId, int setNumber, int reps, BigDecimal weight) {
        Map<String, Object> exerciseSetCreateRequest = new HashMap<>();
        exerciseSetCreateRequest.put("exerciseId", exerciseId);
        exerciseSetCreateRequest.put("setNumber", setNumber);
        exerciseSetCreateRequest.put("reps", reps);
        exerciseSetCreateRequest.put("weight", weight);
        return authorizedRequest(token).body(exerciseSetCreateRequest).when().post("/workout-sessions/{sessionId}/sets", sessionId);
    }

    public Response getExerciseSets(String token, String sessionId) {
        return authorizedRequest(token).when().get("/workout-sessions/{sessionId}/sets", sessionId);
    }

    public Response getExerciseSet(String token, String sessionId, String setId) {
        return authorizedRequest(token).when().get("/workout-sessions/{sessionId}/sets/{setId}", sessionId, setId);
    }

    public Response deleteExerciseSet(String token, String sessionId, String setId) {
        return authorizedRequest(token).when().delete("/workout-sessions/{sessionId}/sets/{setId}", sessionId, setId);
    }

    public Response updateExerciseSet(String token, String sessionId, String setId, int setNumber, int reps, BigDecimal weight) {
        Map<String, Object> exerciseSetUpdateRequest = new HashMap<>();
        exerciseSetUpdateRequest.put("setNumber", setNumber);
        exerciseSetUpdateRequest.put("reps", reps);
        exerciseSetUpdateRequest.put("weight", weight);
        return authorizedRequest(token).body(exerciseSetUpdateRequest).when().put("/workout-sessions/{sessionId}/sets/{setId}", sessionId, setId);

    }

    public Response getExerciseSetsWithoutAuth(String sessionId) {
        return unauthorizedRequest()
                .when()
                .get("/workout-sessions/{sessionId}/sets", sessionId);
    }

    public Response getExerciseSetsWithInvalidToken(String sessionId) {
        return authorizedRequest("invalid.jwt.token")
                .when()
                .get("/workout-sessions/{sessionId}/sets", sessionId);
    }
}

