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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Feature("User Management")
@Story("User Registration")
public class UserApiTest extends BaseTest {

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
    @DisplayName("User cannot register with already in use email")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotRegisterWithAlreadyInUseEmail() {
        Map<String,Object> map = new HashMap<>();
        String email = "email-" + UUID.randomUUID().toString() + "@example.com";
        map.put("firstName", "First");
        map.put("lastName", "LastName");
        map.put("email", email);
        map.put("password", "password");
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(201);
        given().contentType(ContentType.JSON).body(map).when().post("/users").then().statusCode(409);

    }

    static Stream<Arguments> invalidRegisterCredentials() {
        return Stream.of(
                Arguments.of(null, "Last Name", "email@example.com", "password"),
                Arguments.of("First Name", null, "email@example.com", "password"),
                Arguments.of("First Name", "Last Name", null, "password"),
                Arguments.of("First Name", "Last Name", "invalid-email", "password"),
                Arguments.of("First Name", "Last Name", "email@example.com", "123")
        );
    }
}
