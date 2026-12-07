package org.dewqryp.fittrack.api.auth;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.AuthApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;


import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;
@Feature("Authentication")
@Story("User Login")
public class AuthApiTest extends BaseTest {
    private final AuthApiClient authApiClient = new AuthApiClient();
    @Test
    @DisplayName("Login with wrong password fails")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotLoginUser() {
        String email = TestDataFactory.createUserAndGetEmail();
        String password = "Wrong-Password";
        authApiClient.login(email, password).then().statusCode(401);
    }

    @ParameterizedTest
    @MethodSource("invalidLoginCredentials")
    @DisplayName("User cannot login with invalid credentials")
    void shouldNotLoginWithInvalidCredentials(String email, String password) {
        authApiClient.login(email, password).then().statusCode(400);
    }

    static Stream<Arguments> invalidLoginCredentials(){
        return Stream.of(
                Arguments.of(null, "password"),
                Arguments.of("test@example.com", null),
                Arguments.of(" ", "password"),
                Arguments.of("invalid-email", "password"),
                Arguments.of("test@example.com", "123")
        );
    }

    @Test
    @DisplayName("Successfully login user")
    @Severity(SeverityLevel.CRITICAL)
    void shouldLoginUser(){
        String email = TestDataFactory.createUserAndGetEmail();
        authApiClient.login(email, "password").then().statusCode(200)
                .body("accessToken", notNullValue())
                .body("accessToken", not(emptyString()));
    }

    @Test
    @DisplayName("Successfully login user with access token")
    @Severity(SeverityLevel.CRITICAL)
    void shouldLoginUserWithToken(){
        String email = TestDataFactory.createUserAndGetEmail();
        String token = authApiClient.login(email, "password").then().statusCode(200)
                .body("accessToken", notNullValue())
                .body("accessToken", not(emptyString())).extract().path("accessToken");
        authorizedRequest(token).when().get("/users/me").then()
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
