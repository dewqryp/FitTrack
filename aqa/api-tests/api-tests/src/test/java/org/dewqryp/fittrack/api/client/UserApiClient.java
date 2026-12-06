package org.dewqryp.fittrack.api.client;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserApiClient {
    public Response createTestUser(String firstName, String lastName, String email, String password, String role) {
        Map<String,Object> testUserCreateRequest = new HashMap<>();
        testUserCreateRequest.put("firstName", firstName);
        testUserCreateRequest.put("lastName", lastName);
        testUserCreateRequest.put("email", email);
        testUserCreateRequest.put("password", password);
        testUserCreateRequest.put("role", role);
        return given().contentType(ContentType.JSON).body(testUserCreateRequest).when().post("/test-support/users");
    }
}
