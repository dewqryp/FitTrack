package org.dewqryp.fittrack.api.bodymeasurements;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.BodyMeasurementApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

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

    @ParameterizedTest
    @DisplayName("User cannot create body measurement with invalid weight")
    @MethodSource("invalidWeights")
    void shouldNotCreateBodyMeasurementsWithInvalidWeight(BigDecimal weight){
        String token = TestDataFactory.createUserAndGetToken();
        bodyMeasurementApiClient.createBodyMeasurement(token, weight, 12, "Notes").then().statusCode(400);
    }

    static Stream<Arguments> invalidWeights() {
        return Stream.of(
                Arguments.of((BigDecimal) null),
                Arguments.of(BigDecimal.ZERO),
                Arguments.of(BigDecimal.valueOf(-1))
        );
    }

    @ParameterizedTest
    @DisplayName("User cannot create body measurement with invalid body fat percentage")
    @ValueSource(ints = {-1, 101})
    void shouldNotCreateBodyMeasurementsWithInvalidBodyFat(int bodyFatPercentage){
        String token = TestDataFactory.createUserAndGetToken();
        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(60.2), bodyFatPercentage, "Notes").then().statusCode(400);
    }

    @Test
    @DisplayName("Creates body measurement without optional fields")
    void shouldCreateBodyMeasurementWithoutOptionalFields() {
        String token = TestDataFactory.createUserAndGetToken();

        bodyMeasurementApiClient.createBodyMeasurement(token, BigDecimal.valueOf(60.2), null, null)
                .then().statusCode(201).body("weight", equalTo(60.2f)).body("bodyFatPercentage", nullValue()).body("notes", nullValue());
    }

    @Test
    @DisplayName("User cannot get body measurements with invalid JWT")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetBodyMeasurementsWithInvalidToken() {
        bodyMeasurementApiClient.getBodyMeasurementsWithInvalidToken().then()
                .statusCode(401);
    }
}
