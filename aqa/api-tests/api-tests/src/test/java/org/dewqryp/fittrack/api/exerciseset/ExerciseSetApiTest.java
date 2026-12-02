package org.dewqryp.fittrack.api.exerciseset;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ExerciseSetApiTest extends BaseTest {
    @Test
    void shouldCreateExerciseSet(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> exerciseSetCreateRequest = new HashMap<>();
        exerciseSetCreateRequest.put("exerciseId", exerciseId);
        exerciseSetCreateRequest.put("setNumber", 1);
        exerciseSetCreateRequest.put("reps", 12);
        exerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        given().contentType(ContentType.JSON).body(exerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());


    }

    @Test
    void shouldGetExerciseSets(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        Map<String,Object> secondExerciseSetCreateRequest = new HashMap<>();
        secondExerciseSetCreateRequest.put("exerciseId", exerciseId);
        secondExerciseSetCreateRequest.put("setNumber", 2);
        secondExerciseSetCreateRequest.put("reps", 12);
        secondExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201);
        given().contentType(ContentType.JSON).body(secondExerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201);
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets", workoutSessionId).then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("exerciseId", everyItem(equalTo(exerciseId)))
                .body("workoutSessionId", everyItem(equalTo(workoutSessionId)))
                .body("[0].setNumber", equalTo(1))
                .body("[1].setNumber", equalTo(2))
                .body("reps", everyItem(equalTo(12)))
                .body("weight", everyItem(equalTo(82.5F)))
                .body("createdAt", everyItem(notNullValue()));


    }

    @Test
    void shouldUpdateExerciseSet(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        String exerciseSetId = given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201).extract().path("id");
        Map<String,Object> exerciseSetUpdateRequest = new HashMap<>();
        exerciseSetUpdateRequest.put("setNumber", 2);
        exerciseSetUpdateRequest.put("reps", 10);
        exerciseSetUpdateRequest.put("weight", BigDecimal.valueOf(100));
        given().contentType(ContentType.JSON).body(exerciseSetUpdateRequest).header("Authorization", "Bearer " + token).when().put("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(2))
                .body("reps", equalTo(10))
                .body("weight", equalTo(100))
                .body("createdAt", notNullValue());

    }

    @Test
    void shouldDeleteExerciseSet(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        String exerciseSetId = given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + token).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " + token).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(204);
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{sessionId}/sets", workoutSessionId).then().statusCode(200)
                .body("id", not(hasItem(exerciseSetId)));
        given().header("Authorization", "Bearer " + token).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }

    @Test
    void shouldNotGetSomeoneElseExerciseSet(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String firstEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", firstEmail);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", firstEmail);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","John");
        secondUserMap.put("lastName","Doe");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        String exerciseSetId = given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " + secondToken).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId).then().statusCode(404);
    }
    @Test
    void shouldNotUpdateSomeoneElseExerciseSet(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String firstEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", firstEmail);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", firstEmail);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","John");
        secondUserMap.put("lastName","Doe");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        String exerciseSetId = given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201).extract().path("id");
        Map<String,Object> exerciseSetUpdateRequest = new HashMap<>();
        exerciseSetUpdateRequest.put("setNumber", 2);
        exerciseSetUpdateRequest.put("reps", 2);
        exerciseSetUpdateRequest.put("weight", BigDecimal.valueOf(12.5));
        given().header("Authorization", "Bearer " + secondToken).contentType(ContentType.JSON).body(exerciseSetUpdateRequest).when().put("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + firstToken).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }

    @Test
    void shouldNotDeleteSomeoneElseExerciseSet(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String firstEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", firstEmail);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", firstEmail);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","John");
        secondUserMap.put("lastName","Doe");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then().extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        String workoutSessionId = given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions")
                .then().statusCode(201).extract().path("id");

        String exerciseId = given().header("Authorization", "Bearer " + firstToken).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        Map<String,Object> firstExerciseSetCreateRequest = new HashMap<>();
        firstExerciseSetCreateRequest.put("exerciseId", exerciseId);
        firstExerciseSetCreateRequest.put("setNumber", 1);
        firstExerciseSetCreateRequest.put("reps", 12);
        firstExerciseSetCreateRequest.put("weight", BigDecimal.valueOf(82.5));
        String exerciseSetId = given().contentType(ContentType.JSON).body(firstExerciseSetCreateRequest).header("Authorization", "Bearer " + firstToken).when().post("/workout-sessions/{sessionId}/sets", workoutSessionId)
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " + secondToken).when().delete("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + firstToken).when().get("/workout-sessions/{sessionId}/sets/{setId}", workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }
}
