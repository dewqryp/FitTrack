package org.dewqryp.fittrack.api.workoutsession;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class WorkoutSessionApiTest extends BaseTest {
    @Test
    void shouldCreateWorkoutSession(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String workoutPlanId = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutSessionMap = new HashMap<>();
        workoutSessionMap.put("workoutPlanId", workoutPlanId);
        workoutSessionMap.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(workoutSessionMap).header("Authorization", "Bearer " + token).when().post("/workout-sessions")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("notes", equalTo("Notes"));

    }

    @Test
    void shouldGetWorkoutSessions(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions")
                .then()
                .statusCode(200)
                .body("id", hasItem(workoutSessionId))
                .body("workoutPlanId", hasItem(workoutPlanId))
                .body("notes", hasItem("Notes"));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions/" + workoutSessionId)
                .then()
                .statusCode(200)
                .body("startedAt", notNullValue())
                .body("finishedAt", nullValue());
    }

    @Test
    void shouldGetWorkoutSessionById(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/workout-sessions/" + workoutSessionId)
                .then()
                .statusCode(200)
                .body("startedAt", notNullValue())
                .body("finishedAt", nullValue())
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("notes", equalTo("Notes"));
    }

    @Test
    void shouldUpdateWorkoutSession(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        Map<String,Object> workoutSessionUpdateRequest = new HashMap<>();
        workoutSessionUpdateRequest.put("notes", "Updated notes");
        given().contentType(ContentType.JSON).body(workoutSessionUpdateRequest).header("Authorization", "Bearer " + token).when().put("/workout-sessions/{id}", workoutSessionId)
                .then().statusCode(200).body("notes", equalTo("Updated notes"))
                .body("id", equalTo(workoutSessionId))
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("startedAt", notNullValue());
    }

    @Test
    void shouldFinishWorkoutSession(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", workoutSessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue())
                .body("startedAt", notNullValue())
                .body("id", equalTo(workoutSessionId))
                .body("workoutPlanId", equalTo(workoutPlanId))
                .body("notes", equalTo("Notes"));
        given().header("Authorization", "Bearer " + token).when().get("/workout-sessions/{id}", workoutSessionId)
                .then().statusCode(200)
                .body("finishedAt", notNullValue());
    }
    @Test
    void shouldNotFinishAlreadyFinishedWorkoutSession(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", workoutSessionId)
                .then().statusCode(200);
        given().header("Authorization", "Bearer " + token).when().post("/workout-sessions/{id}/finish", workoutSessionId)
                .then().statusCode(409);


    }

    @Test
    void shouldNotGetSomeoneElseWorkoutSession(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", email);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", email);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","Yaroslav");
        secondUserMap.put("lastName","Yaroshevskiy");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given().header("Authorization", "Bearer " + secondToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(404);
    }

    @Test
    void shouldNotUpdateSomeoneElseWorkoutSession(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", email);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", email);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","Yaroslav");
        secondUserMap.put("lastName","Yaroshevskiy");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        Map<String,Object> workoutSessionUpdateRequestMap = new HashMap<>();
        workoutSessionUpdateRequestMap.put("notes", "Updated notes");
        given().contentType(ContentType.JSON).body(workoutSessionUpdateRequestMap).header("Authorization", "Bearer " + secondToken).when().put("/workout-sessions/{id}", workoutSessionId)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " + firstToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(200)
                .body("notes", equalTo("Notes"));
    }
    @Test
    void shouldNotDeleteSomeoneElseWorkoutSession(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", email);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> firstLoginMap = new HashMap<>();
        firstLoginMap.put("email", email);
        firstLoginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(firstLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
        Map<String,Object> secondUserMap = new HashMap<>();
        String secondEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        secondUserMap.put("firstName","Yaroslav");
        secondUserMap.put("lastName","Yaroshevskiy");
        secondUserMap.put("password", "password");
        secondUserMap.put("email", secondEmail);
        given().contentType(ContentType.JSON).body(secondUserMap).post("/users").then().statusCode(201);
        Map<String,Object> secondLoginMap = new HashMap<>();
        secondLoginMap.put("email", secondEmail);
        secondLoginMap.put("password", "password");
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then()
                .statusCode(200).body("accessToken", notNullValue()).body("accessToken", not(emptyString()))
                .extract().path("accessToken");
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
        given().header("Authorization", "Bearer " + secondToken).when().delete("/workout-sessions/{id}", workoutSessionId).then().statusCode(401);
        given().header("Authorization", "Bearer " + firstToken).when().get("/workout-sessions/{id}", workoutSessionId).then().statusCode(200);

    }
}
