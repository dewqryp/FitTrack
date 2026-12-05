package org.dewqryp.fittrack.api.bodymeasurements;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.assertions.ApiAssertions;
import org.dewqryp.fittrack.api.client.BodyMeasurementApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;

@Feature("Body Measurements")
@Story("Body Measurement Management")
public class BodyMeasurementsApiTest extends BaseTest {

    private final BodyMeasurementApiClient bodyMeasurementApiClient = new BodyMeasurementApiClient();

    @Test
    @DisplayName("Creates body measurement successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateBodyMeasurement(){
        String token = TestDataFactory.createUserAndGetToken();
        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(60.2), 12, "Notes")
                .then().statusCode(201)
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
        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(60.2), 12, "Notes").then().statusCode(201);
        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(58.5), 10, "Second Notes").then().statusCode(201);
        bodyMeasurementApiClient.getBodyMeasurements(token).then().statusCode(200)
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
        bodyMeasurementApiClient.getBodyMeasurements(null).then().statusCode(401);

    }

    @Test
    @DisplayName("User cannot create body measurement without access token")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotCreateBodyMeasurementWithoutToken(){
        bodyMeasurementApiClient.createBodyMeasurement(null,BigDecimal.valueOf(60.2), 12, "Notes").then().statusCode(401);

    }

    @Test
    @DisplayName("User cannot get another user's body measurements")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseBodyMeasurements(){
        String token = TestDataFactory.createUserAndGetToken();
        String secondToken = TestDataFactory.createUserAndGetToken();
        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(60.2), 12, "Notes").then().statusCode(201);
        bodyMeasurementApiClient.getBodyMeasurements(secondToken).then().statusCode(200)
                .body("$", empty());

    }


}
