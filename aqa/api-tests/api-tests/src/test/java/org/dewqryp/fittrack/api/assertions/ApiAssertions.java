package org.dewqryp.fittrack.api.assertions;

import io.restassured.response.Response;

import static org.hamcrest.Matchers.notNullValue;

public final class ApiAssertions {
    private ApiAssertions() {}
    public static void assertResourceHasId(Response response) {
        response.then().body("id", notNullValue());
    }
}
