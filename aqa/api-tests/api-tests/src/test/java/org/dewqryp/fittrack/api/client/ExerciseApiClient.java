package org.dewqryp.fittrack.api.client;

import io.restassured.response.Response;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;

public final class ExerciseApiClient {
    public Response getExercises(String token) {
        return authorizedRequest(token).when().get("/exercises");
    }

    public Response getExercise(String token, String exerciseId) {
        return authorizedRequest(token).when().get("/exercises/{id}", exerciseId);
    }


}
