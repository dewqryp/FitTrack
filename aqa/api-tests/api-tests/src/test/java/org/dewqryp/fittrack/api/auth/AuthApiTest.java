package org.dewqryp.fittrack.api.auth;

import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.factory.TestDataFactory;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AuthApiTest extends BaseTest {
    @Test
    void shouldNotLoginUser() {
        String email = TestDataFactory.createUserAndGetEmail();
        String password = "Wrong-Password";
        Map<String,Object> userMap = new HashMap<>();
        userMap.put("email", email);
        userMap.put("password", password);
        given().contentType(ContentType.JSON).body(userMap).when().post("/auth/login").then().statusCode(401);
    }

    @Test
    void shouldLoginUser(){
        Map<String, Object> map = new HashMap<>();
        String email = TestDataFactory.createUserAndGetEmail();
        map.put("email", email);
        map.put("password", "password");
        given().contentType(ContentType.JSON).body(map).when().post("/auth/login").then().statusCode(200)
                .body("accessToken", notNullValue())
                .body("accessToken", not(emptyString()));
    }

    @Test
    void shouldLoginUserWithToken(){
        Map<String, Object> map = new HashMap<>();
        String email = TestDataFactory.createUserAndGetEmail();
        map.put("email", email);
        map.put("password", "password");
        String token = given().contentType(ContentType.JSON).body(map).when().post("/auth/login").then().statusCode(200)
                .body("accessToken", notNullValue())
                .body("accessToken", not(emptyString()))
                .extract().path("accessToken");
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + token).when().get("/users/me").then()
                .body("email", equalTo(email)).statusCode(200);
    }
    
    @Test
    void shouldNotLoginUserWithoutToken(){
        given().when().get("/users/me").then()
                .statusCode(401);
    }

    @Test
    void shouldNotLoginUserWithInvalidToken(){
        given().header("Authorization", "Bearer " + "wrong-token").when().get("/users/me").then().statusCode(401);
    }
}
