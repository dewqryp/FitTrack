
package org.dewqryp.fittrack.ui.base;

import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.factory.DriverFactory;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.dewqryp.fittrack.ui.pages.WorkoutPlanExercisesPage;
import org.dewqryp.fittrack.ui.pages.WorkoutsPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BaseTest {
    protected WebDriver driver;

    @BeforeEach
    public void setup() {
        driver = DriverFactory.createDriver();
        driver.manage().window().maximize();
    }

    @AfterEach
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected String getBaseUrl() {
        return ConfigReader.getProperty("base.url");
    }

    protected void loginAsTestUser() {
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");

        assertNotNull(email, "FITTRACK_TEST_EMAIL is not set");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD is not set");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getBaseUrl());
        loginPage.login(email, password);

        assertTrue(
                loginPage.isRedirectedToDashboard(),
                "User was not redirected to dashboard after login"
        );
    }

    protected String createUniqueWorkoutName() {
        return "Workout " + UUID.randomUUID();
    }

    protected WorkoutPlanExercisesPage openWorkoutPlanExercisesPage(String planName) {
        WorkoutsPage workoutsPage = new WorkoutsPage(driver);
        workoutsPage.open(getBaseUrl());
        workoutsPage.createPlan(planName, "Description");
        workoutsPage.manageExercises(planName);

        return new WorkoutPlanExercisesPage(driver);
    }
}
