package org.dewqryp.fittrack.api.auth;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
@Feature("Authentication")
@Story("User Login")
public class AuthApiTest extends BaseTest {
    @Test
    @DisplayName("Login with wrong password fails")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotLoginUser() {
        String email = TestDataFactory.createUserAndGetEmail();
        String password = "Wrong-Password";
        Map<String,Object> userMap = new HashMap<>();
        userMap.put("email", email);
        userMap.put("password", password);
        given().contentType(ContentType.JSON).body(userMap).when().post("/auth/login").then().statusCode(401);
    }

    @Test
    @DisplayName("Successfully login user")
    @Severity(SeverityLevel.CRITICAL)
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
    @DisplayName("Successfully login user with access token")
    @Severity(SeverityLevel.CRITICAL)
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
    @DisplayName("Profile access fails without JWT")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotLoginUserWithoutToken(){
        given().when().get("/users/me").then()
                .statusCode(401);
    }

    @Test
    @DisplayName("Profile access fails with invalid JWT")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotLoginUserWithInvalidToken(){
        given().header("Authorization", "Bearer " + "wrong-token").when().get("/users/me").then().statusCode(401);
    }
}
