
package org.dewqryp.fittrack.api.factory;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.client.UserApiClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.notNullValue;

public class TestDataFactory {

    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String PASSWORD = "password";
    private static final String WORKOUT_PLAN_NAME = "WorkoutPlan";
    private static final String WORKOUT_PLAN_DESCRIPTION = "This is a test workout plan";
    private static final String SESSION_NOTES = "Notes";

    private static String loginAndGetToken(String email, String password){
        Map<String, Object> loginMap = new HashMap<>();
        loginMap.put("email", email);
        loginMap.put("password", password);

        return RestAssured.given().contentType(ContentType.JSON).body(loginMap).when().post("/auth/login")
                .then().statusCode(200).body("accessToken", notNullValue()).extract().path("accessToken");
    }
    private static String registerUser() {
        String email = "email-" + UUID.randomUUID() + "@example.com";

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("firstName", FIRST_NAME);
        userMap.put("lastName", LAST_NAME);
        userMap.put("password", PASSWORD);
        userMap.put("email", email);

        RestAssured.given().contentType(ContentType.JSON).body(userMap).when().post("/users")
                .then().statusCode(201);

        return email;
    }

    public static String createUserAndGetToken() {
        String email = registerUser();
        return loginAndGetToken(email, PASSWORD);
    }

    public static String createUserWithRoleAndGetToken(String role){
        String email = "email-" + UUID.randomUUID() + "@example.com";
        new UserApiClient().createTestUser(FIRST_NAME, LAST_NAME, email, PASSWORD, role).then().statusCode(201);
        return loginAndGetToken(email, PASSWORD);
    }

    public static String createUserAndGetEmail() {
        return registerUser();
    }



    public static String createWorkoutPlan(String token) {
        Map<String, Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", WORKOUT_PLAN_NAME);
        workoutPlanMap.put("description", WORKOUT_PLAN_DESCRIPTION);

        return authorizedRequest(token).contentType(ContentType.JSON).body(workoutPlanMap).post("/workout-plans").then()
                .statusCode(201).body("id", notNullValue()).extract().path("id");
    }

    public static String createWorkoutSession(String token, String workoutPlanId) {
        Map<String, Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", SESSION_NOTES);

        return authorizedRequest(token).contentType(ContentType.JSON).body(workoutSessionMap).when().post("/workout-sessions").then()
                .statusCode(201).body("id", notNullValue()).extract().path("id");
    }


    public static String createExerciseSet(String token, String sessionId, String exerciseId, int setNumber, int reps, BigDecimal weight) {
        Map<String, Object> exerciseSetCreateRequest = new HashMap<>();
        exerciseSetCreateRequest.put("exerciseId", exerciseId);
        exerciseSetCreateRequest.put("setNumber", setNumber);
        exerciseSetCreateRequest.put("reps", reps);
        exerciseSetCreateRequest.put("weight", weight);

        return authorizedRequest(token).contentType(ContentType.JSON).body(exerciseSetCreateRequest).when().post("/workout-sessions/{sessionId}/sets", sessionId)
                .then().statusCode(201).body("id", notNullValue()).extract().path("id");
    }
}
