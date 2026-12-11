package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.dewqryp.fittrack.ui.pages.WorkoutPlanExercisesPage;
import org.dewqryp.fittrack.ui.pages.WorkoutSessionPage;
import org.dewqryp.fittrack.ui.pages.WorkoutsPage;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutSessionTest extends BaseTest {

    @Test
    public void shouldStartWorkoutSession(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        assertTrue(loginPage.isRedirectedToDashboard());
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(ConfigReader.getProperty("base.url"));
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
        planPage.startWorkout();
        WorkoutSessionPage workoutSessionPage = new WorkoutSessionPage(driver);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlContains("workout-sessions"));
        assertTrue(driver.getCurrentUrl().contains("workout-sessions"));
        assertEquals(planName, workoutSessionPage.getWorkoutPlanTitle());
        assertTrue(workoutSessionPage.isFinishButtonDisplayed());
        assertTrue(workoutSessionPage.isRestTimerDisplayed());
        assertTrue(workoutSessionPage.isStartButtonDisplayed());
        workoutSessionPage.finishSession();
    }

    @Test
    public void shouldChangeRestTime(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");
        loginPage.login(email, password);
        assertTrue(loginPage.isRedirectedToDashboard());
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(ConfigReader.getProperty("base.url"));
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
        planPage.startWorkout();
        WorkoutSessionPage workoutSessionPage = new WorkoutSessionPage(driver);
        workoutSessionPage.selectRestDuration("120");
        assertEquals("120", workoutSessionPage.getSelectedRestTime());
        workoutSessionPage.finishSession();
    }
}
