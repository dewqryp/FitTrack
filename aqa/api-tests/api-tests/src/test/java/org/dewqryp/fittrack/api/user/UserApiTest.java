package org.dewqryp.fittrack.api.user;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserApiTest extends BaseTest {
    @Test
    void shouldNotPostUserWithoutEmail() {
        Map<String,Object> map = new HashMap<>();
        map.put("firstName", "Alex");
        map.put("lastName", "LastName");
        map.put("password", "password");
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(400);
    }
    @Test
    void shouldNotPostUserWithInvalidEmail() {
        Map<String,Object> map = new HashMap<>();
        map.put("firstName", "Alex");
        map.put("lastName", "LastName");
        map.put("password", "password");
        map.put("email", "invalid");
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(400);
    }

    @Test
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
}
