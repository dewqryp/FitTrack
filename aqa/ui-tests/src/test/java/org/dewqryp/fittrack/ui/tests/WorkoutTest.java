package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.WorkoutsPage;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutTest extends BaseTest {
    @Test
    void shouldCreateWorkoutPlan(){
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String planName = createUniqueWorkoutName();
        workoutsPage.open(getBaseUrl());
        workoutsPage.createPlan(planName, "Workout plan");
        assertTrue(workoutsPage.isPageDisplayed());
        assertEquals("Workout plans", workoutsPage.getPageTitle());
        assertEquals("Workout plan created successfully.", workoutsPage.getSuccessMessage());
        assertTrue(workoutsPage.getPlanNames().contains(planName));

    }

    @Test
    void shouldEditWorkoutPlan(){
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String planName = createUniqueWorkoutName();
        workoutsPage.open(getBaseUrl());
        workoutsPage.createPlan(planName, "Workout plan");
        String updatedPlanName = planName + " Updated";
        workoutsPage.editPlan(planName, updatedPlanName, "Updated description");
        assertEquals("Workout plan updated successfully.", workoutsPage.getSuccessMessage());
        assertTrue(workoutsPage.getPlanNames().contains(updatedPlanName));
        assertTrue(workoutsPage.getPlanDescriptions().contains("Updated description"));
    }

    @Test
    void shouldDeleteWorkoutPlan(){
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String planName = createUniqueWorkoutName();
        workoutsPage.open(getBaseUrl());
        workoutsPage.createPlan(planName, "Workout plan");
        workoutsPage.deletePlan(planName);
        assertEquals("Workout plan deleted successfully.", workoutsPage.getSuccessMessage());
        assertFalse(workoutsPage.getPlanNames().contains(planName));
    }

    @Test
    void shouldNotDeleteWorkoutPlan(){
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String planName = createUniqueWorkoutName();
        workoutsPage.open(getBaseUrl());
        workoutsPage.createPlan(planName, "Workout plan");
        workoutsPage.cancelDeletePlan(planName);
        assertTrue(workoutsPage.getPlanNames().contains(planName));
        assertFalse(workoutsPage.getPlanNames().isEmpty());
    }

    @Test
    void shouldCheckWorkoutsPage(){
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        assertEquals("Workout plans", workoutsPage.getPageTitle());
        assertTrue(workoutsPage.isPageDisplayed(), "Workout page is not displayed");
        assertTrue(workoutsPage.isCreatePlanButtonDisplayed(), "Create plan button is not displayed");
        assertTrue(workoutsPage.isCreatePlanFormDisplayed(), "Create plan form is not displayed");
        assertTrue(workoutsPage.isPlanDescriptionInputDisplayed(), "Plan description is not displayed");
        assertTrue(workoutsPage.isPlanNameInputDisplayed(), "Plan name is not displayed");
        assertTrue(workoutsPage.getPlanCardsCount() > 0 || workoutsPage.isEmptyStateDisplayed(), "Either workout plans or empty state should be displayed");
    }


    @Test
    void shouldNotCreateWorkoutPlanWhenNameContainsOnlyWhitespace() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);

        workoutsPage.open(getBaseUrl());
        workoutsPage.waitUntilPlansAreDisplayed();
        int initialPlansCount = workoutsPage.getPlanCardsCount();

        workoutsPage.createPlan("   ", "Valid description");

        assertEquals(
                "Please fill in both fields.",
                workoutsPage.getErrorMessage()
        );

        assertEquals(
                initialPlansCount,
                workoutsPage.getPlanCardsCount(),
                "A workout plan should not be created"
        );
    }


    @Test
    void shouldNotCreateWorkoutPlanWhenDescriptionContainsOnlyWhitespace() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);

        workoutsPage.open(getBaseUrl());

        workoutsPage.waitUntilPlansAreDisplayed();

        int initialPlansCount = workoutsPage.getPlanCardsCount();
        String planName = "Workout " + UUID.randomUUID();

        workoutsPage.createPlan(planName, "   ");

        assertEquals("Please fill in both fields.", workoutsPage.getErrorMessage());

        assertEquals(initialPlansCount, workoutsPage.getPlanCardsCount(), "A workout plan should not be created");
    }

    @Test
    void shouldNotUpdateWorkoutPlanWhenDescriptionContainsOnlyWhitespace() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);

        workoutsPage.open(getBaseUrl());


        String planName = createUniqueWorkoutName();
        String originalDescription = "Original description" + UUID.randomUUID();

        workoutsPage.createPlan(planName, originalDescription);
        workoutsPage.editPlan(planName, planName, "   ");

        assertEquals("Please fill in both fields.", workoutsPage.getErrorMessage());

        workoutsPage.cancelEditPlan();

        assertTrue(workoutsPage.getPlanNames().contains(planName));
        assertTrue(workoutsPage.getPlanDescriptions().contains(originalDescription));
    }

    @Test
    void shouldNotUpdateWorkoutPlanWhenNameContainsOnlyWhitespace() {
        loginAsTestUser();
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();
        String originalDescription = "Original description " + UUID.randomUUID();

        workoutsPage.createPlan(planName, originalDescription);
        workoutsPage.editPlan(planName, "   ", originalDescription);

        assertEquals(
                "Please fill in both fields.",
                workoutsPage.getErrorMessage()
        );

        workoutsPage.cancelEditPlan();

        assertTrue(workoutsPage.getPlanNames().contains(planName));
        assertTrue(workoutsPage.getPlanDescriptions().contains(originalDescription));
    }

    @Test
    void shouldTrimWorkoutPlanNameAndDescriptionWhenCreating() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();
        String description = "Workout plan description";

        workoutsPage.createPlan(
                "   " + planName + "   ",
                "   " + description + "   "
        );

        assertEquals(
                "Workout plan created successfully.",
                workoutsPage.getSuccessMessage()
        );

        assertTrue(
                workoutsPage.getPlanNames().contains(planName),
                "Plan name should be trimmed before saving"
        );

        assertTrue(
                workoutsPage.getPlanDescriptions().contains(description),
                "Plan description should be trimmed before saving"
        );
    }

    @Test
    void shouldCancelWorkoutPlanEditingWithoutSavingChanges() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();
        String description = "Original workout description";

        workoutsPage.createPlan(planName, description);

        assertEquals(
                "Workout plan created successfully.",
                workoutsPage.getSuccessMessage()
        );

        workoutsPage.startEditPlan(planName);

        workoutsPage.cancelEditPlan();

        assertFalse(
                workoutsPage.isEditWorkoutFormDisplayed(),
                "Edit form should disappear after canceling"
        );

        assertTrue(
                workoutsPage.getPlanNames().contains(planName),
                "Original plan name should remain unchanged"
        );

        assertTrue(
                workoutsPage.getPlanDescriptions().contains(description),
                "Original description should remain unchanged"
        );
    }

    @Test
    void shouldTrimWorkoutPlanNameAndDescriptionWhenUpdating() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String originalName = createUniqueWorkoutName();
        String updatedName = originalName + " Updated";
        String updatedDescription = "Updated workout description";

        workoutsPage.createPlan(originalName, "Original description");

        workoutsPage.editPlan(
                originalName,
                "   " + updatedName + "   ",
                "   " + updatedDescription + "   "
        );

        assertEquals(
                "Workout plan updated successfully.",
                workoutsPage.getSuccessMessage()
        );

        assertTrue(
                workoutsPage.getPlanNames().contains(updatedName),
                "Updated plan name should be trimmed before saving"
        );

        assertTrue(
                workoutsPage.getPlanDescriptions().contains(updatedDescription),
                "Updated plan description should be trimmed before saving"
        );

        assertFalse(
                workoutsPage.getPlanNames().contains("   " + updatedName + "   ")
        );
    }

    @Test
    void shouldPopulateWorkoutPlanFieldsWhenEditing() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();
        String description = "Original workout description";

        workoutsPage.createPlan(planName, description);

        workoutsPage.startEditPlan(planName);

        assertEquals(
                planName,
                workoutsPage.getEditingPlanName(),
                "Edit name field should contain the current plan name"
        );

        assertEquals(
                description,
                workoutsPage.getEditingPlanDescription(),
                "Edit description field should contain the current description"
        );
    }

    @Test
    void shouldClearCreateFormAfterSuccessfulWorkoutPlanCreation() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();
        String description = "Workout plan description";

        workoutsPage.createPlan(planName, description);

        assertEquals(
                "Workout plan created successfully.",
                workoutsPage.getSuccessMessage()
        );

        assertEquals(
                "",
                workoutsPage.getPlanNameInputValue(),
                "Plan name input should be cleared after creation"
        );

        assertEquals(
                "",
                workoutsPage.getPlanDescriptionInputValue(),
                "Plan description input should be cleared after creation"
        );

        assertTrue(workoutsPage.getPlanNames().contains(planName));
    }

    @Test
    void shouldCloseEditFormAfterSuccessfulWorkoutPlanUpdate() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String originalName = createUniqueWorkoutName();
        String updatedName = originalName + " Updated";
        String updatedDescription = "Updated workout description";

        workoutsPage.createPlan(originalName, "Original description");

        workoutsPage.editPlan(
                originalName,
                updatedName,
                updatedDescription
        );

        assertEquals(
                "Workout plan updated successfully.",
                workoutsPage.getSuccessMessage()
        );

        assertFalse(
                workoutsPage.isEditWorkoutFormDisplayed(),
                "Edit form should disappear after successful update"
        );

        assertTrue(workoutsPage.getPlanNames().contains(updatedName));
        assertTrue(workoutsPage.getPlanDescriptions().contains(updatedDescription));
    }

    @Test
    void shouldNotShowSuccessMessageWhenWorkoutPlanDeletionIsCancelled() {
        loginAsTestUser();

        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());

        String planName = createUniqueWorkoutName();

        workoutsPage.createPlan(planName, "Workout plan");

        workoutsPage.cancelDeletePlan(planName);

        assertTrue(
                workoutsPage.getPlanNames().contains(planName),
                "Workout plan should remain after canceling deletion"
        );

        assertFalse(
                workoutsPage.getSuccessMessage().equals("Workout plan deleted successfully."),
                "Deletion success message should not be displayed"
        );
    }
}
