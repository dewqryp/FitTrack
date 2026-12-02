package org.dewqryp.fittrack.api;



import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class HealthApiTest extends BaseTest {

    @Test
    void shouldGetHealth(){
        given().when().get("/health").then().statusCode(200).body("status", equalTo("UP")).body("service",  equalTo("fittrack-backend"));
    }
}
