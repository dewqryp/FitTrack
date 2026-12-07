package org.dewqryp.fittrack.api.client;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;

public final class BodyMeasurementApiClient {
    public Response createBodyMeasurement(String token, BigDecimal weight, Integer bodyFatPercentage, String notes) {
        Map<String, Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", weight);
        bodyMeasurementCreateRequest.put("bodyFatPercentage", bodyFatPercentage);
        bodyMeasurementCreateRequest.put("notes", notes);
        return authorizedRequest(token).body(bodyMeasurementCreateRequest).when().post("/body-measurements");
    }

    public Response getBodyMeasurements(String token) {
        return authorizedRequest(token).when().get("/body-measurements");
    }

    public Response getBodyMeasurementsWithInvalidToken() {
        return authorizedRequest("invalid.jwt.token")
                .when()
                .get("/body-measurements");
    }
}
