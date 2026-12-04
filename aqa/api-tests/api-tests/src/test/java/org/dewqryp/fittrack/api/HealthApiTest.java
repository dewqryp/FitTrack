package org.dewqryp.fittrack.api;



import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
@Feature("Health Check")
@Story("Backend availability")
public class HealthApiTest extends BaseTest {

    @Test
    @DisplayName("Получение статуса здоровья backend")
    void shouldGetHealth(){
        given().when().get("/health").then().statusCode(200).body("status", equalTo("UP")).body("service",  equalTo("fittrack-backend"));
    }
}
