package org.dewqryp.fittrack.factory;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class TestDataFactory {
    public static String createUserAndGetToken(){
        Map<String,Object> userMap = new HashMap<>();
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        userMap.put("firstName","John");
        userMap.put("lastName","Doe");
        userMap.put("password", "password");
        userMap.put("email", email);
        given().contentType(ContentType.JSON).body(userMap).post("/users").then().statusCode(201);
        Map<String,Object> loginMap = new HashMap<>();
        loginMap.put("email", email);
        loginMap.put("password", "password");
        return given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).body("accessToken", notNullValue()).extract().path("accessToken");
    }

    public static RequestSpecification authorizedRequest(String token){
        return RestAssured.given().header("Authorization", "Bearer " + token);
    }

    public static String createWorkoutPlan(String token){
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        return authorizedRequest(token).contentType(ContentType.JSON).body(workoutPlanMap).when().post("/workout-plans")
                .then().statusCode(201).extract().body().path("id");
    }

    public static String createWorkoutSession(String token, String workoutPlanId){
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        return authorizedRequest(token).contentType(ContentType.JSON).body(workoutSessionMap).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");
    }
    public static String createExerciseSet(String token, String sessionId, String exerciseId, int setNumber, int reps, BigDecimal weight){
        Map<String,Object> exerciseSetCreateRequest = new HashMap<>();
        exerciseSetCreateRequest.put("exerciseId", exerciseId);
        exerciseSetCreateRequest.put("setNumber", setNumber);
        exerciseSetCreateRequest.put("reps", reps);
        exerciseSetCreateRequest.put("weight", weight);
        return authorizedRequest(token).contentType(ContentType.JSON).body(exerciseSetCreateRequest).when().post("/workout-sessions/{sessionId}/sets", sessionId)
                .then().statusCode(201).extract().body().path("id");
    }
    public static String createUserAndGetEmail(){
            Map<String,Object> userMap = new HashMap<>();
            String email = "email-" + UUID.randomUUID().toString() + "@example.com";
            userMap.put("firstName","John");
            userMap.put("lastName","Doe");
            userMap.put("password", "password");
            userMap.put("email", email);
            return given().contentType(ContentType.JSON).body(userMap).post("/users").then().statusCode(201).extract().path("email");

    }
}
