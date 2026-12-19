package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.pages.WorkoutPlanExercisesPage;
import org.dewqryp.fittrack.ui.pages.WorkoutsPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutPlanExerciseTest extends BaseTest {
    @Test
    void shouldAddExerciseToWorkoutPlan() {
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);
        WorkoutPlanExercisesPage workoutPlanExercisesPage = new WorkoutPlanExercisesPage(driver);
        workoutPlanExercisesPage.selectExercise("Bench Press");
        workoutPlanExercisesPage.enterReps("12");
        workoutPlanExercisesPage.enterRest("60");
        workoutPlanExercisesPage.enterSets("3");
        workoutPlanExercisesPage.addExercise();
        assertTrue(workoutPlanExercisesPage.isSuccessMessageDisplayed());
        assertEquals("Exercise added to workout plan.", workoutPlanExercisesPage.getSuccessMessage());
        assertTrue(workoutPlanExercisesPage.getExerciseNames().contains("Bench Press"), "Bench Press should be displayed in the workout plan");

    }

    @Test
    void shouldUpdateExerciseInWorkoutPlan() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);
        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);
        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();
        assertTrue(planPage.isSuccessMessageDisplayed());
        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "4", "10", "90", "0");
        planPage.saveExerciseChanges("Bench Press");
        assertEquals("Exercise updated successfully.", planPage.getSuccessMessage());
        String details = planPage.getExerciseTrainingDetails("Bench Press");
        assertTrue(details.contains("4 sets × 10 reps"));
        assertTrue(details.contains("Rest: 90 seconds"));
    }

    @Test
    void shouldDeleteExerciseInWorkoutPlan() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);
        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);
        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();
        assertTrue(planPage.isSuccessMessageDisplayed());
        planPage.removeExercise("Bench Press");
        planPage.confirmRemoval();
        assertEquals("Exercise removed from workout plan.", planPage.getSuccessMessage());
        assertFalse(planPage.isExerciseDisplayed("Bench Press"), "Bench Press should no longer be displayed in the workout plan");
    }

    @Test
    void shouldNotAllowAddingSameExerciseTwice() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);
        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(planPage.isExerciseAvailable("Bench Press"), "Bench Press should initially be available");

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();
        assertTrue(planPage.isSuccessMessageDisplayed());
        assertFalse(planPage.isExerciseAvailable("Bench Press"), "Bench Press should no longer be available after being added");

        assertEquals(1, planPage.getExerciseNames().stream().filter("Bench Press"::equals).count(), "Workout plan should contain Bench Press exactly once");
    }
    @ParameterizedTest
    @MethodSource("invalidExerciseParameters")
    void shouldNotAllowAddingExerciseWithInvalidParameters(String sets, String reps, String rest, String expectedInvalidField) {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();

        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets(sets);
        planPage.enterReps(reps);
        planPage.enterRest(rest);

        boolean isInvalid = switch (expectedInvalidField) {
            case "sets" -> planPage.isSetsInvalid();
            case "reps" -> planPage.isRepsInvalid();
            case "rest" -> planPage.isRestInvalid();
            default -> throw new IllegalArgumentException(
                    "Unknown field: " + expectedInvalidField
            );
        };
        planPage.addExercise();
        assertTrue(isInvalid,
                expectedInvalidField + " field should be invalid");

        assertTrue(planPage.getExerciseNames().isEmpty());
    }

    @Test
    void shouldAllowAddingExerciseWithMinimumValidParameters() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);
        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);
        planPage.selectExercise("Bench Press");
        planPage.enterSets("1");
        planPage.enterReps("1");
        planPage.enterRest("0");
        planPage.addExercise();
        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        assertTrue(planPage.getExerciseNames().contains("Bench Press"), "Bench Press should be added with minimum valid parameters");
    }


    static Stream<Arguments> invalidExerciseParameters() {
        return Stream.of(
                Arguments.of("0", "10", "60", "sets"),
                Arguments.of("3", "0", "60", "reps"),
                Arguments.of("3", "10", "-1", "rest")
        );
    }

    @Test
    void shouldDisableAddExerciseButtonWhenNoExerciseIsSelected() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(planPage.isAddExerciseButtonDisabled(), "Add exercise button should be disabled when no exercise is selected");
    }

    @Test
    void shouldEnableAddExerciseButtonWhenExerciseIsSelected() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(planPage.isAddExerciseButtonDisabled(), "Add exercise button should be disabled when no exercise is selected");

        planPage.selectExercise("Bench Press");

        assertFalse(planPage.isAddExerciseButtonDisabled(), "Add exercise button should be enabled when exercise is selected");
    }

    @Test
    void shouldCheckWorkoutPlanExercisePage(){
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);
        assertEquals(planName, planPage.getPlanTitle(), "Plan title should be the same as the expected value");
        assertEquals("Exercises in this plan", planPage.getPlanExercisesTitle());
        assertTrue(planPage.isExerciseRepsDisplayed(), "Reps should be displayed");
        assertTrue(planPage.isExerciseSetsDisplayed(), "Sets should be displayed");
        assertTrue(planPage.isExerciseRestDisplayed(),  "Rests should be displayed");
        assertTrue(planPage.isExerciseSelectDisplayed(),  "Select should be displayed");
        assertTrue(planPage.isAddExerciseButtonDisplayed(),  "Add exercise button should be displayed");
        assertTrue(planPage.isEmptyStateDisplayed() || planPage.isExercisesGridDisplayed(), "Either exercises grid or empty state should be displayed");
    }


    @Test
    void shouldMakeExerciseAvailableAfterRemovingItFromWorkoutPlan() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertTrue(planPage.isExerciseDisplayed("Bench Press"));
        assertFalse(planPage.isExerciseAvailable("Bench Press"));

        planPage.removeExercise("Bench Press");
        planPage.confirmRemoval();

        assertEquals(
                "Exercise removed from workout plan.",
                planPage.getSuccessMessage()
        );

        assertFalse(planPage.isExerciseDisplayed("Bench Press"));
        assertTrue(
                planPage.isExerciseAvailable("Bench Press"),
                "Bench Press should become available after removal"
        );
    }

    @Test
    void shouldDisableStartWorkoutButtonWhenPlanHasNoExercises() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(
                planPage.isStartWorkoutButtonDisabled(),
                "Start workout button should be disabled when the plan has no exercises"
        );
    }

    @Test
    void shouldEnableStartWorkoutButtonWhenPlanHasExercises() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(planPage.isStartWorkoutButtonDisabled());

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals(
                "Exercise added to workout plan.",
                planPage.getSuccessMessage()
        );

        assertFalse(
                planPage.isStartWorkoutButtonDisabled(),
                "Start workout button should be enabled when the plan has exercises"
        );
    }

    @Test
    void shouldCancelExerciseEditingWithoutSavingChanges() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals(
                "Exercise added to workout plan.",
                planPage.getSuccessMessage()
        );

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "5", "15", "120", "0");
        planPage.cancelExerciseEditing("Bench Press");

        assertEquals(
                originalDetails,
                planPage.getExerciseTrainingDetails("Bench Press"),
                "Exercise details should remain unchanged after cancelling editing"
        );
    }

    @Test
    void shouldSortExercisesByOrderAfterUpdatingExercise() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        planPage.selectExercise("Squat");
        planPage.enterSets("3");
        planPage.enterReps("10");
        planPage.enterRest("90");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "3", "12", "60", "5");
        planPage.saveExerciseChanges("Bench Press");

        assertEquals("Exercise updated successfully.", planPage.getSuccessMessage());

        assertEquals(List.of("Squat", "Bench Press"), planPage.getExerciseNames(), "Exercises should be sorted by order index");
    }

    @Test
    void shouldKeepExerciseWhenRemovalIsCancelled() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        planPage.removeExercise("Bench Press");
        planPage.cancelRemoval();

        assertTrue(planPage.isExerciseDisplayed("Bench Press"), "Exercise should remain in the plan after cancelling removal");

        assertFalse(planPage.isExerciseAvailable("Bench Press"), "Exercise should remain unavailable for adding again");
    }


    @Test
    void shouldDisableStartWorkoutButtonAfterRemovingLastExercise() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertTrue(planPage.isStartWorkoutButtonDisabled());

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        assertFalse(planPage.isStartWorkoutButtonDisabled(), "Start workout button should be enabled after adding an exercise");

        planPage.removeExercise("Bench Press");
        planPage.confirmRemoval();

        assertEquals("Exercise removed from workout plan.", planPage.getSuccessMessage());

        assertTrue(planPage.isStartWorkoutButtonDisabled(), "Start workout button should be disabled after removing the last exercise");
    }


    @Test
    void shouldResetExerciseFormAfterAddingExercise() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("5");
        planPage.enterReps("15");
        planPage.enterRest("120");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        assertEquals("Select an exercise", planPage.getSelectedExercise());
        assertEquals("3", planPage.getSetsValue());
        assertEquals("10", planPage.getRepsValue());
        assertEquals("90", planPage.getRestValue());
    }


    @Test
    void shouldNotAllowUpdatingExerciseWithInvalidSets() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "0", "12", "60", "0");

        assertTrue(planPage.isEditSetsInvalid("Bench Press"), "Sets field should be invalid when its value is zero");

        planPage.saveExerciseChanges("Bench Press");

        assertTrue(planPage.isEditSetsInvalid("Bench Press"), "Invalid exercise should remain in edit mode");

        planPage.cancelExerciseEditing("Bench Press");

        assertEquals(originalDetails, planPage.getExerciseTrainingDetails("Bench Press"), "Exercise details should remain unchanged");
    }


    @Test
    void shouldUpdateExerciseOrderWithoutChangingTrainingDetails() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("4");
        planPage.enterReps("12");
        planPage.enterRest("90");
        planPage.addExercise();

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "4", "12", "90", "5");
        planPage.saveExerciseChanges("Bench Press");

        assertEquals("Exercise updated successfully.", planPage.getSuccessMessage());

        assertEquals(originalDetails, planPage.getExerciseTrainingDetails("Bench Press"), "Changing exercise order should not change training details");
    }

    @Test
    void shouldNotAllowUpdatingExerciseWithInvalidReps() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "3", "0", "60", "0");

        assertTrue(planPage.isEditRepsInvalid("Bench Press"));

        planPage.saveExerciseChanges("Bench Press");

        assertTrue(planPage.isEditRepsInvalid("Bench Press"));

        planPage.cancelExerciseEditing("Bench Press");

        assertEquals(
                originalDetails,
                planPage.getExerciseTrainingDetails("Bench Press")
        );
    }

    @Test
    void shouldNotAllowUpdatingExerciseWithInvalidRest() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "3", "12", "-1", "0");

        assertTrue(planPage.isEditRestInvalid("Bench Press"));

        planPage.saveExerciseChanges("Bench Press");

        assertTrue(planPage.isEditRestInvalid("Bench Press"));

        planPage.cancelExerciseEditing("Bench Press");

        assertEquals(
                originalDetails,
                planPage.getExerciseTrainingDetails("Bench Press")
        );
    }

    @Test
    void shouldNotAllowUpdatingExerciseWithInvalidOrder() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "3", "12", "60", "-1");

        assertTrue(planPage.isEditOrderInvalid("Bench Press"));

        planPage.saveExerciseChanges("Bench Press");

        assertTrue(planPage.isEditOrderInvalid("Bench Press"));

        planPage.cancelExerciseEditing("Bench Press");

        assertEquals(
                originalDetails,
                planPage.getExerciseTrainingDetails("Bench Press")
        );
    }

    @Test
    void shouldAllowUpdatingExerciseWithMinimumValidParameters() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String originalDetails = planPage.getExerciseTrainingDetails("Bench Press");

        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "1", "1", "0", "0");
        planPage.saveExerciseChanges("Bench Press");

        assertNotEquals(
                originalDetails,
                planPage.getExerciseTrainingDetails("Bench Press")
        );

        assertFalse(planPage.isEditFormDisplayed("Bench Press"));
    }

    @Test
    void shouldNotChangeOtherExercisesWhenUpdatingExercise() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        planPage.selectExercise("Bench Press");
        planPage.enterSets("3");
        planPage.enterReps("12");
        planPage.enterRest("60");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        planPage.selectExercise("Squat");
        planPage.enterSets("4");
        planPage.enterReps("10");
        planPage.enterRest("90");
        planPage.addExercise();

        assertEquals("Exercise added to workout plan.", planPage.getSuccessMessage());

        String squatDetailsBefore = planPage.getExerciseTrainingDetails("Squat");

        // Update first exercise
        planPage.clickEditExercise("Bench Press");
        planPage.editExerciseDetails("Bench Press", "5", "8", "120", "0");
        planPage.saveExerciseChanges("Bench Press");

        assertEquals(
                squatDetailsBefore,
                planPage.getExerciseTrainingDetails("Squat")
        );

        assertEquals(
                "5 sets × 8 reps Rest: 120 seconds",
                planPage.getExerciseTrainingDetails("Bench Press")
        );
    }

    @Test
    void shouldNavigateBackToWorkoutPlans() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = "Workout Plan " + UUID.randomUUID();
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        WorkoutPlanExercisesPage planPage = new WorkoutPlanExercisesPage(driver);

        assertEquals(planName, planPage.getPlanTitle());

        planPage.clickBackToPlans();

        assertTrue(
                workoutsPage.isPageDisplayed(),
                "User should be redirected to the workout plans page"
        );

        assertTrue(
                workoutsPage.getPlanNames().contains(planName),
                "Previously created workout plan should remain in the list"
        );
    }
}
