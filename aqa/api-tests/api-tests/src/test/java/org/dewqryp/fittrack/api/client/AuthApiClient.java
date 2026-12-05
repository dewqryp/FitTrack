package org.dewqryp.fittrack.api.client;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public final class AuthApiClient {
    public Response registerUser(String firstName, String lastName, String email, String password) {
        Map<String, Object> userCreateRequest = new HashMap<>();
        userCreateRequest.put("firstName", firstName);
        userCreateRequest.put("lastName", lastName);
        userCreateRequest.put("email", email);
        userCreateRequest.put("password", password);
        return RestAssured.given().contentType(ContentType.JSON).body(userCreateRequest).when().post("/users");
    }

    public Response login(String email, String password) {
        Map<String, Object> userLoginRequest = new HashMap<>();
        userLoginRequest.put("email", email);
        userLoginRequest.put("password", password);
        return RestAssured.given().contentType(ContentType.JSON).body(userLoginRequest).when().post("/auth/login");
    }
}
