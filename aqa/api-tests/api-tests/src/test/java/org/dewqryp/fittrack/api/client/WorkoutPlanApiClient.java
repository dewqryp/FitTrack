package org.dewqryp.fittrack.api.client;


import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;

public final class WorkoutPlanApiClient {
    public Response createWorkoutPlan(String token, String name, String description) {
        Map<String, Object> workoutPlanCreateRequest = new HashMap<>();
        workoutPlanCreateRequest.put("name", name);
        workoutPlanCreateRequest.put("description", description);
        return authorizedRequest(token).body(workoutPlanCreateRequest).when().post("/workout-plans");
    }

    public Response getWorkoutPlans(String token) {
        return authorizedRequest(token).when().get("/workout-plans");
    }

    public Response getWorkoutPlan(String token, String workoutPlanId) {
        return authorizedRequest(token).when().get("/workout-plans/{id}", workoutPlanId);
    }

    public Response updateWorkoutPlan(String token, String workoutPlanId, String name, String description) {
        Map<String, Object> workoutPlanUpdateRequest = new HashMap<>();
        workoutPlanUpdateRequest.put("name", name);
        workoutPlanUpdateRequest.put("description", description);
        return authorizedRequest(token).body(workoutPlanUpdateRequest).when().put("/workout-plans/{id}", workoutPlanId);
    }

    public Response deleteWorkoutPlan(String token, String workoutPlanId) {
        return authorizedRequest(token).when().delete("/workout-plans/{id}", workoutPlanId);
    }

}
