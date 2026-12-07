package org.dewqryp.fittrack.api.exerciseset;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.dewqryp.fittrack.api.BaseTest;
import org.dewqryp.fittrack.api.client.ExerciseSetApiClient;
import org.dewqryp.fittrack.api.factory.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.stream.Stream;

import static org.dewqryp.fittrack.api.specification.RequestSpecFactory.authorizedRequest;
import static org.hamcrest.Matchers.*;

@Feature("Exercise Sets")
@Story("Exercise Sets Management")
public class ExerciseSetApiTest extends BaseTest {

    private final ExerciseSetApiClient exerciseSetApiClient =  new ExerciseSetApiClient();

    @Test
    @DisplayName("Creates exercise set successfully")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        exerciseSetApiClient.createExerciseSet(token, exerciseId, workoutSessionId, 1, 12, BigDecimal.valueOf(82.5))
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());


    }

    @Test
    @DisplayName("Retrieves all exercise sets successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldGetExerciseSets(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12 , BigDecimal.valueOf(82.5));
        TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 2, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.getExerciseSets(token, workoutSessionId).then().statusCode(200)
                .body("$", hasSize(2))
                .body("id", everyItem(notNullValue()))
                .body("exerciseId", everyItem(equalTo(exerciseId)))
                .body("workoutSessionId", everyItem(equalTo(workoutSessionId)))
                .body("setNumber", hasItems(1, 2))
                .body("reps", everyItem(equalTo(12)))
                .body("weight", everyItem(equalTo(82.5F)))
                .body("createdAt", everyItem(notNullValue()));


    }

    @Test
    @DisplayName("Updates exercise set successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldUpdateExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.updateExerciseSet(token, workoutSessionId, exerciseSetId, 2, 10, BigDecimal.valueOf(100f))
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(2))
                .body("reps", equalTo(10))
                .body("weight", equalTo(100f))
                .body("createdAt", notNullValue());

    }

    @Test
    @DisplayName("Delete exercise set successfully")
    @Severity(SeverityLevel.NORMAL)
    void shouldDeleteExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.deleteExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(204);
        exerciseSetApiClient.getExerciseSets(token, workoutSessionId).then().statusCode(200)
                .body("id", not(hasItem(exerciseSetId)));
        exerciseSetApiClient.deleteExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot get another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotGetSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.getExerciseSet(secondToken, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
    }
    @Test
    @DisplayName("User cannot update another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotUpdateSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.updateExerciseSet(secondToken, workoutSessionId, exerciseSetId, 2, 2, BigDecimal.valueOf(12.5))
                .then().statusCode(404);
        exerciseSetApiClient.getExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("User cannot delete another user's exercise set")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotDeleteSomeoneElseExerciseSet(){
        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);
        String secondToken = TestDataFactory.createUserAndGetToken();

        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");
        String exerciseSetId = TestDataFactory.createExerciseSet(token, workoutSessionId, exerciseId, 1, 12, BigDecimal.valueOf(82.5));
        exerciseSetApiClient.deleteExerciseSet(secondToken, workoutSessionId, exerciseSetId)
                .then().statusCode(404);
        exerciseSetApiClient.getExerciseSet(token, workoutSessionId, exerciseSetId)
                .then().statusCode(200)
                .body("id", equalTo(exerciseSetId))
                .body("exerciseId", equalTo(exerciseId))
                .body("workoutSessionId", equalTo(workoutSessionId))
                .body("setNumber", equalTo(1))
                .body("reps", equalTo(12))
                .body("weight", equalTo(82.5F))
                .body("createdAt", notNullValue());
    }

    @ParameterizedTest
    @MethodSource("invalidExerciseSetData")
    @DisplayName("Cannot create exercise set with invalid data")
    void shouldNotCreateExerciseSetWithInvalidData(int setNumber, int reps, BigDecimal weight) {

        String token = TestDataFactory.createUserAndGetToken();
        String workoutPlanId = TestDataFactory.createWorkoutPlan(token);
        String workoutSessionId = TestDataFactory.createWorkoutSession(token, workoutPlanId);

        String exerciseId = authorizedRequest(token).when().get("/exercises")
                .then().statusCode(200).extract().path("[0].id");

        exerciseSetApiClient.createExerciseSet(token, exerciseId, workoutSessionId, setNumber, reps, weight)
                .then().statusCode(400);
    }

    static Stream<Arguments> invalidExerciseSetData() {
        return Stream.of(
                Arguments.of(0, 12, BigDecimal.valueOf(82.5)),
                Arguments.of(1, 0, BigDecimal.valueOf(82.5)),
                Arguments.of(1, 12, BigDecimal.valueOf(-1)),
                Arguments.of(1, 12, (BigDecimal) null)
        );
    }

    @Test
    @DisplayName("User cannot get non-existent exercise set")
    void shouldNotGetNonExistentExerciseSet() {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        exerciseSetApiClient.getExerciseSet(token, sessionId, UUID.randomUUID().toString())
                .then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot update non-existent exercise set")
    void shouldNotUpdateNonExistentExerciseSet() {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        exerciseSetApiClient.updateExerciseSet(token, sessionId, UUID.randomUUID().toString(), 1, 10, BigDecimal.valueOf(50)).then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot delete non-existent exercise set")
    void shouldNotDeleteNonExistentExerciseSet() {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        exerciseSetApiClient.deleteExerciseSet(token, sessionId, UUID.randomUUID().toString())
                .then().statusCode(404);
    }

    @Test
    @DisplayName("User cannot get exercise sets without JWT")
    void shouldNotGetExerciseSetsWithoutToken() {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        exerciseSetApiClient.getExerciseSetsWithoutAuth(sessionId).then().statusCode(401);
    }

    @Test
    @DisplayName("User cannot get exercise sets with invalid JWT")
    void shouldNotGetExerciseSetsWithInvalidToken() {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);

        exerciseSetApiClient.getExerciseSetsWithInvalidToken(sessionId).then().statusCode(401);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Cannot create exercise set with invalid set number")
    void shouldNotCreateExerciseSetWithInvalidSetNumber(int setNumber) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when()
                .get("/exercises").then().statusCode(200).extract().path("[0].id");

        exerciseSetApiClient.createExerciseSet(token, exerciseId, sessionId,
                        setNumber, 10, BigDecimal.valueOf(50))
                .then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Cannot create exercise set with invalid reps")
    void shouldNotCreateExerciseSetWithInvalidReps(int reps) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when()
                .get("/exercises").then().statusCode(200).extract().path("[0].id");

        exerciseSetApiClient.createExerciseSet(token, exerciseId, sessionId, 1, reps, BigDecimal.valueOf(50)).then().statusCode(400);
    }

    @ParameterizedTest
    @MethodSource("invalidWeights")
    @DisplayName("Cannot create exercise set with invalid weight")
    void shouldNotCreateExerciseSetWithInvalidWeight(BigDecimal weight) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when()
                .get("/exercises").then().statusCode(200).extract().path("[0].id");

        exerciseSetApiClient.createExerciseSet(token, exerciseId, sessionId, 1, 10, weight).then().statusCode(400);
    }

    static Stream<Arguments> invalidWeights() {
        return Stream.of(
                Arguments.of((BigDecimal) null),
                Arguments.of(BigDecimal.valueOf(-1))
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Cannot update exercise set with invalid set number")
    void shouldNotUpdateExerciseSetWithInvalidSetNumber(int setNumber) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");

        String setId = TestDataFactory.createExerciseSet(token, sessionId, exerciseId, 1, 10, BigDecimal.valueOf(50));

        exerciseSetApiClient.updateExerciseSet(token, sessionId, setId, setNumber, 10, BigDecimal.valueOf(50)).then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Cannot update exercise set with invalid reps")
    void shouldNotUpdateExerciseSetWithInvalidReps(int reps) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");

        String setId = TestDataFactory.createExerciseSet(token, sessionId, exerciseId, 1, 10, BigDecimal.valueOf(50));

        exerciseSetApiClient.updateExerciseSet(token, sessionId, setId, 1, reps, BigDecimal.valueOf(50)).then().statusCode(400);
    }

    @ParameterizedTest
    @MethodSource("invalidWeights")
    @DisplayName("Cannot update exercise set with invalid weight")
    void shouldNotUpdateExerciseSetWithInvalidWeight(BigDecimal weight) {
        String token = TestDataFactory.createUserAndGetToken();
        String planId = TestDataFactory.createWorkoutPlan(token);
        String sessionId = TestDataFactory.createWorkoutSession(token, planId);
        String exerciseId = authorizedRequest(token).when().get("/exercises").then().statusCode(200).extract().path("[0].id");

        String setId = TestDataFactory.createExerciseSet(token, sessionId, exerciseId, 1, 10, BigDecimal.valueOf(50));

        exerciseSetApiClient.updateExerciseSet(token, sessionId, setId, 1, 10, weight).then().statusCode(400);
    }
}
