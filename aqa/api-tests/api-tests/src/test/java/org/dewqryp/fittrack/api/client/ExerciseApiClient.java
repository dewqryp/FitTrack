package org.dewqryp.fittrack.api.client;

import io.restassured.response.Response;
import org.dewqryp.fittrack.api.factory.JwtTokenTestFactory;

import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.unauthorizedRequest;

public final class ExerciseApiClient {
    public Response getExercises(String token) {
        return authorizedRequest(token).when().get("/exercises");
    }

    public Response getExercise(String token, String exerciseId) {
        return authorizedRequest(token).when().get("/exercises/{id}", exerciseId);
    }

    public Response createExercise(String token, String name, String description, String muscleGroup, String equipment){
        Map<String, Object> exerciseCreateRequest = new HashMap<>();
        exerciseCreateRequest.put("name", name);
        exerciseCreateRequest.put("description", description);
        exerciseCreateRequest.put("muscleGroup", muscleGroup);
        exerciseCreateRequest.put("equipment", equipment);
        return authorizedRequest(token).body(exerciseCreateRequest).when().post("/exercises");
    }

    public Response updateExercise(String token, String exerciseId, String name, String description, String muscleGroup, String equipment){
        Map<String, Object> exerciseUpdateRequest = new HashMap<>();
        exerciseUpdateRequest.put("name", name);
        exerciseUpdateRequest.put("description", description);
        exerciseUpdateRequest.put("muscleGroup", muscleGroup);
        exerciseUpdateRequest.put("equipment", equipment);
        return authorizedRequest(token).body(exerciseUpdateRequest).when().put("/exercises/{id}", exerciseId);
    }

    public Response deleteExercise(String token, String exerciseId){
        return authorizedRequest(token).when().delete("/exercises/{id}", exerciseId);
    }

    public Response getExercisesWithoutAuth() {
        return unauthorizedRequest().when().get("/exercises");
    }

    public Response createExerciseWithoutAuth(String name, String description, String muscleGroup, String equipment) {
        Map<String, Object> exerciseCreateRequest = new HashMap<>();
        exerciseCreateRequest.put("name", name);
        exerciseCreateRequest.put("description", description);
        exerciseCreateRequest.put("muscleGroup", muscleGroup);
        exerciseCreateRequest.put("equipment", equipment);

        return unauthorizedRequest().body(exerciseCreateRequest).when().post("/exercises");
    }

    public Response getExercisesWithInvalidToken() {
        return authorizedRequest("invalid.jwt.token").when().get("/exercises");
    }

    public Response getExerciseWithExpiredToken() {
        return authorizedRequest(JwtTokenTestFactory.createExpiredJHwtToken()).when().get("/exercises");
    }
}
