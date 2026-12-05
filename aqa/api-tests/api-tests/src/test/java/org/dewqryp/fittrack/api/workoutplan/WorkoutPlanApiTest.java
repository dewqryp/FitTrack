package org.dewqryp.fittrack.api.workoutplan;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;
@Feature("Workout Plans")
@Story("Workout Plan CRUD")
public class WorkoutPlanApiTest extends BaseTest {
    @Test
    @DisplayName("Creates workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        Map<String,Object> workoutPlanMap = new HashMap<>();
        workoutPlanMap.put("name", "WorkoutPlan");
        workoutPlanMap.put("description", "This is a test workout plan");
        authorizedRequest(token).contentType(ContentType.JSON).body(workoutPlanMap).when().post("/workout-plans")
                .then().statusCode(201).body("id", notNullValue()).body("ownerId", notNullValue()).body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("Retrieves all workout plans")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutPlans(){
        String token = TestDataFactory.createUserAndGetToken();
        TestDataFactory.createWorkoutPlan(token);
       authorizedRequest(token).when().get("/workout-plans").then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("ownerId", everyItem(notNullValue()))
                .body("name", hasItem("WorkoutPlan"))
                .body("description", hasItem("This is a test workout plan"))
                .body("createdAt", everyItem(notNullValue()));

    }

    @Test
    @DisplayName("Retrieves workout plan by ID")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetWorkoutPlanById(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
       authorizedRequest(token).when().get("/workout-plans/{id}", id).then().statusCode(200)
                .body("id", equalTo(id))
                .body("ownerId", notNullValue())
                .body("name",equalTo("WorkoutPlan"))
                .body("description", equalTo("This is a test workout plan"))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("Updates workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldUpdateWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
        Map<String,Object> workoutPlanUpdateMap = new HashMap<>();
        workoutPlanUpdateMap.put("name", "Updated WorkoutPlan");
        workoutPlanUpdateMap.put("description", "This is updated test workout plan");
       authorizedRequest(token).contentType(ContentType.JSON).body(workoutPlanUpdateMap).when().put("/workout-plans/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("Updated WorkoutPlan"))
                .body("description", equalTo("This is updated test workout plan"));
    }

    @Test
    @DisplayName("Deletes workout plan successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldDeleteWorkoutPlan(){
        String token = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(token);
        authorizedRequest(token).when().delete("/workout-plans/{id}", id)
                .then().statusCode(204);
        authorizedRequest(token).when().get("/workout-plans/{id}", id).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot delete another user's workout plan")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotDeleteSomeoneElseWorkoutPlan(){
        String firstToken = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        String id = TestDataFactory.createWorkoutPlan(firstToken);
        authorizedRequest(secondToken).when().delete("/workout-plans/{id}", id)
                .then().statusCode(404);
        authorizedRequest(firstToken).when().get("/workout-plans/{id}", id).then().statusCode(200);

    }
}
