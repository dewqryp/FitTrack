package org.dewqryp.fittrack.api.workoutplan;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class WorkoutPlanApiTest extends BaseTest {
    @Test
    void shouldCreateWorkoutPlan(){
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
        given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).body("id", notNullValue()).body("ownerId", notNullValue()).body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    void shouldGetWorkoutPlans(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201);
        given().header("Authorization", "Bearer " + token).when().get("/workout-plans").then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("ownerId", everyItem(notNullValue()))
                .body("name", hasItem("WorkoutPlan"))
                .body("description", hasItem("This is a test workout plan"))
                .body("createdAt", everyItem(notNullValue()));

    }

    @Test
    void shouldGetWorkoutPlanById(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String id = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " +  token).when().get("/workout-plans/{id}", id).then().statusCode(200)
                .body("id", equalTo(id))
                .body("ownerId", notNullValue())
                .body("name",equalTo("WorkoutPlan"))
                .body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    void shouldUpdateWorkoutPlan(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String id = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        Map<String,Object> workoutPlanUpdateMap = new HashMap<>();
        workoutPlanUpdateMap.put("name", "Updated WorkoutPlan");
        workoutPlanUpdateMap.put("description", "This is updated test workout plan");
        given().contentType(ContentType.JSON).body(workoutPlanUpdateMap).header("Authorization", "Bearer " + token).when().put("/workout-plans/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("Updated WorkoutPlan"))
                .body("description", equalTo("This is updated test workout plan"));
    }

    @Test
    void shouldDeleteWorkoutPlan(){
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
        String token = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String id = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + token).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " + token).when().delete("/workout-plans/{id}", id)
                .then().statusCode(204);
        given().header("Authorization", "Bearer " + token).when().get("/workout-plans/{id}", id).then().statusCode(404);
    }

    @Test
    void shouldNotDeleteSomeoneElseWorkoutPlan(){
        Map<String,Object> firstUserMap = new HashMap<>();
        String firstEmail = "email-" + UUID.randomUUID().toString() + "@example.com";
        firstUserMap.put("firstName","John");
        firstUserMap.put("lastName","Doe");
        firstUserMap.put("password", "password");
        firstUserMap.put("email", firstEmail);
        given().contentType(ContentType.JSON).body(firstUserMap).post("/users").then().statusCode(201);
        Map<String,Object> loginMap = new HashMap<>();
        loginMap.put("email", firstEmail);
        loginMap.put("password", "password");
        String firstToken = given().contentType(ContentType.JSON).body(loginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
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
        String secondToken = given().contentType(ContentType.JSON).body(secondLoginMap).post("/auth/login").then().statusCode(200).extract().path("accessToken");
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        String id = given().contentType(ContentType.JSON).body(workoutPlanMap).header("Authorization", "Bearer " + firstToken).when().post("/workout-plans")
                .then().statusCode(201).extract().path("id");
        given().header("Authorization", "Bearer " + secondToken).when().delete("/workout-plans/{id}", id)
                .then().statusCode(404);
        given().header("Authorization", "Bearer " +  firstToken).when().get("/workout-plans/{id}", id).then().statusCode(200);

    }
}
