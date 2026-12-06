package org.dewqryp.fittrack.api.user;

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
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Feature("User Management")
@Story("User Registration")
public class UserApiTest extends BaseTest {
    @Test
    @DisplayName("Registration fails when email is missing")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotPostUserWithoutEmail() {
        Map<String,Object> map = new HashMap<>();
        map.put("firstName", "Alex");
        map.put("lastName", "LastName");
        map.put("password", "password");
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(400);
    }
    @Test
    @DisplayName("Registration fails when email is invalid")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotPostUserWithInvalidEmail() {
        Map<String,Object> map = new HashMap<>();
        map.put("firstName", "Alex");
        map.put("lastName", "LastName");
        map.put("password", "password");
        map.put("email", "invalid");
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(400);
    }

    @Test
    @DisplayName("User registers successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldPostUser(){
        Map<String,Object> map = new HashMap<>();
        map.put("firstName", "Alex");
        map.put("lastName", "LastName");
        map.put("password", "password");
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        map.put("email", email);
        given().contentType(ContentType.JSON).body(map).when().post("/users").then()
                .statusCode(201)
                .body("firstName", equalTo("Alex"))
                .body("lastName", equalTo("LastName"))
                .body("email", equalTo(email))
                .body("id", notNullValue());

    }

    @Test
    @DisplayName("Checks role of profile")
    @Severity(SeverityLevel.NORMAL)
    void shouldCheckRoleOfProfile() {
        String userToken = TestDataFactory.createUserWithRoleAndGetToken("USER");
        String trainerToken = TestDataFactory.createUserWithRoleAndGetToken("TRAINER");
        String adminToken = TestDataFactory.createUserWithRoleAndGetToken("ADMIN");
        assertNotNull(userToken);
        assertNotNull(trainerToken);
        assertNotNull(adminToken);
    }
}
