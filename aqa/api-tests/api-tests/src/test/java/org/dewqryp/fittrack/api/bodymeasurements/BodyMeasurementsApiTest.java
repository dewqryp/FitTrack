package org.dewqryp.fittrack.api.bodymeasurements;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;

@Feature("Body Measurements")
@Story("Body Measurement Management")
public class BodyMeasurementsApiTest extends BaseTest {
    @Test
    @DisplayName("Creates body measurement successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateBodyMeasurement(){
        String token = TestDataFactory.createUserAndGetToken();
        authorizedRequest(token).contentType(ContentType.JSON).body(createBodyMeasurementRequest(BigDecimal.valueOf(60.2), 12, "Notes")).when().post("/body-measurements").then().statusCode(201)
                .body("id", notNullValue())
                .body("weight", equalTo(60.2f))
                .body("bodyFatPercentage", equalTo(12))
                .body("notes", equalTo("Notes"))
                .body("measuredAt",notNullValue());

    }

    @Test
    @DisplayName("Retrieves all body measurements")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetBodyMeasurements(){
        String token = TestDataFactory.createUserAndGetToken();
        authorizedRequest(token).contentType(ContentType.JSON).body(createBodyMeasurementRequest(BigDecimal.valueOf(60.2), 12, "Notes")).when().post("/body-measurements").then().statusCode(201);
        authorizedRequest(token).contentType(ContentType.JSON).body(createBodyMeasurementRequest(BigDecimal.valueOf(58.5), 10, "Second Notes")).when().post("/body-measurements").then().statusCode(201);
        authorizedRequest(token).when().get("/body-measurements").then().statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("weight", hasItems(60.2f, 58.5f))
                .body("bodyFatPercentage", hasItems(12, 10))
                .body("notes", hasItems("Notes", "Second Notes"))
                .body("measuredAt",everyItem(notNullValue()));


    }


    @Test
    @DisplayName("User cannot get body measurement without access token")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetBodyMeasurementsWithoutToken(){
        given().when().get("/body-measurements").then().statusCode(401);

    }

    @Test
    @DisplayName("User cannot create body measurement without access token")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotCreateBodyMeasurementWithoutToken(){
        given().contentType(ContentType.JSON).body(createBodyMeasurementRequest(BigDecimal.valueOf(60.2), 12, "Notes")).post("/body-measurements").then().statusCode(401);

    }

    @Test
    @DisplayName("User cannot get another user's body measurements")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseBodyMeasurements(){
        String token = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        authorizedRequest(token).contentType(ContentType.JSON).body(createBodyMeasurementRequest(BigDecimal.valueOf(60.2), 12, "Notes")).when().post("/body-measurements").then().statusCode(201);
        authorizedRequest(secondToken).when().get("/body-measurements").then().statusCode(200)
                .body("$", empty());

    }

    private Map<String, Object> createBodyMeasurementRequest(BigDecimal weight, int bodyFatPercentage, String notes){
        Map<String, Object> bodyMeasurementCreateRequest = new HashMap<>();
        bodyMeasurementCreateRequest.put("weight", weight);
        bodyMeasurementCreateRequest.put("bodyFatPercentage", bodyFatPercentage);
        bodyMeasurementCreateRequest.put("notes", notes);
        return bodyMeasurementCreateRequest;

    }
}
