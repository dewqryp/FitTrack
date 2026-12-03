package org.dewqryp.fittrack.api.bodymeasurements;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BodyMeasurementsApiTest extends BaseTest {
    @Test
    void shouldCreateBodyMeasurement(){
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
        Map<String,Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(60.2));
        bodyMeasurementCreateRequest.put("bodyFatPercentage", 12);
        bodyMeasurementCreateRequest.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(bodyMeasurementCreateRequest).header("Authorization", "Bearer " + token).post("/body-measurements").then().statusCode(201)
                .body("id", notNullValue())
                .body("weight", equalTo(60.2f))
                .body("bodyFatPercentage", equalTo(12))
                .body("notes", equalTo("Notes"))
                .body("measuredAt",notNullValue());

    }

    @Test
    void shouldGetBodyMeasurements(){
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
        Map<String,Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(60.2));
        bodyMeasurementCreateRequest.put("bodyFatPercentage", 12);
        bodyMeasurementCreateRequest.put("notes", "Notes");
        Map<String,Object> secondBodyMeasurementCreateRequest = new HashMap<>();
        secondBodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(58.5));
        secondBodyMeasurementCreateRequest.put("bodyFatPercentage", 10);
        secondBodyMeasurementCreateRequest.put("notes", "Second Notes");
        given().contentType(ContentType.JSON).body(bodyMeasurementCreateRequest).header("Authorization", "Bearer " + token).post("/body-measurements").then().statusCode(201);
        given().contentType(ContentType.JSON).body(secondBodyMeasurementCreateRequest).header("Authorization", "Bearer " + token).post("/body-measurements").then().statusCode(201);
        given().header("Authorization", "Bearer " + token).when().get("/body-measurements").then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("[1].weight", equalTo(60.2f))
                .body("[0].weight", equalTo(58.5f))
                .body("[1].bodyFatPercentage", equalTo(12))
                .body("[0].bodyFatPercentage", equalTo(10))
                .body("[1].notes", equalTo("Notes"))
                .body("[0].notes", equalTo("Second Notes"))
                .body("measuredAt",everyItem(notNullValue()));


    }


    @Test
    void shouldNotGetBodyMeasurementsWithoutToken(){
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
        Map<String,Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(60.2));
        bodyMeasurementCreateRequest.put("bodyFatPercentage", 12);
        bodyMeasurementCreateRequest.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(bodyMeasurementCreateRequest).header("Authorization", "Bearer " + token).post("/body-measurements").then().statusCode(201);
        given().when().get("/body-measurements").then().statusCode(401);

    }

    @Test
    void shouldNotCreateBodyMeasurementWithoutToken(){
        Map<String,Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(60.2));
        bodyMeasurementCreateRequest.put("bodyFatPercentage", 12);
        bodyMeasurementCreateRequest.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(bodyMeasurementCreateRequest).post("/body-measurements").then().statusCode(401);

    }

    @Test
    void shouldNotGetSomeoneElseBodyMeasurements(){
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
        Map<String,Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", BigDecimal.valueOf(60.2));
        bodyMeasurementCreateRequest.put("bodyFatPercentage", 12);
        bodyMeasurementCreateRequest.put("notes", "Notes");
        given().contentType(ContentType.JSON).body(bodyMeasurementCreateRequest).header("Authorization", "Bearer " + token).post("/body-measurements").then().statusCode(201);
        given().header("Authorization", "Bearer " + secondToken).when().get("/body-measurements").then().statusCode(200)
                .body("$", empty());

    }
}
