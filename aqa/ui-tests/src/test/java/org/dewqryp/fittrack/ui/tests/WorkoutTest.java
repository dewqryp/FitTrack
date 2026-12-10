package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.dewqryp.fittrack.ui.pages.WorkoutsPage;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutTest extends BaseTest {
    @Test
    void shouldCreateWorkoutPlan(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        String planName = createUniqueWorkoutName();
        assertTrue(loginPage.isRedirectedToDashboard(), "User was not redirected to dashboard");
        workoutsPage.open(ConfigReader.getProperty("base.url"));
        workoutsPage.createPlan(planName, "Workout plan");
        assertTrue(workoutsPage.isPageDisplayed());
        assertEquals("Workout plans", workoutsPage.getPageTitle());
        assertEquals("Workout plan created successfully.", workoutsPage.getSuccessMessage());
        assertTrue(workoutsPage.getPlanNames().contains(planName));

    }

    @Test
    void shouldEditWorkoutPlan(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        String planName = createUniqueWorkoutName();
        assertTrue(loginPage.isRedirectedToDashboard(), "User was not redirected to dashboard");
        workoutsPage.open(ConfigReader.getProperty("base.url"));
        workoutsPage.createPlan(planName, "Workout plan");
        String updatedPlanName = planName + " Updated";
        workoutsPage.editPlan(planName, updatedPlanName, "Updated description");
        assertEquals("Workout plan updated successfully.", workoutsPage.getSuccessMessage());
        assertTrue(workoutsPage.getPlanNames().contains(updatedPlanName));
        assertTrue(workoutsPage.getPlanDescriptions().contains("Updated description"));
    }

    @Test
    void shouldDeleteWorkoutPlan(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        String planName = createUniqueWorkoutName();
        assertTrue(loginPage.isRedirectedToDashboard(), "User was not redirected to dashboard");
        workoutsPage.open(ConfigReader.getProperty("base.url"));
        workoutsPage.createPlan(planName, "Workout plan");
        workoutsPage.deletePlan(planName);
        assertEquals("Workout plan deleted successfully.", workoutsPage.getSuccessMessage());
        assertFalse(workoutsPage.getPlanNames().contains(planName));
    }

    @Test
    void shouldNotDeleteWorkoutPlan(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        String planName = createUniqueWorkoutName();
        assertTrue(loginPage.isRedirectedToDashboard(), "User was not redirected to dashboard");
        workoutsPage.open(ConfigReader.getProperty("base.url"));
        workoutsPage.createPlan(planName, "Workout plan");
        workoutsPage.cancelDeletePlan(planName);
        assertTrue(workoutsPage.getPlanNames().contains(planName));
        assertFalse(workoutsPage.getPlanNames().isEmpty());
    }

    @Test
    void shouldCheckWorkoutsPage(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        assertTrue(loginPage.isRedirectedToDashboard(), "User was not redirected to dashboard");
        workoutsPage.open(ConfigReader.getProperty("base.url"));
        assertEquals("Workout plans", workoutsPage.getPageTitle());
        assertTrue(workoutsPage.isPageDisplayed(), "Workout page is not displayed");
        assertTrue(workoutsPage.isCreatePlanButtonDisplayed(), "Create plan button is not displayed");
        assertTrue(workoutsPage.isCreatePlanFormDisplayed(), "Create plan form is not displayed");
        assertTrue(workoutsPage.isPlanDescriptionInputDisplayed(), "Plan description is not displayed");
        assertTrue(workoutsPage.isPlanNameInputDisplayed(), "Plan name is not displayed");
        assertTrue(workoutsPage.getPlanCardsCount() > 0 || workoutsPage.isEmptyStateDisplayed(), "Either workout plans or empty state should be displayed");
    }
    private String createUniqueWorkoutName(){
        return "Workout " + UUID.randomUUID();
    }
}
