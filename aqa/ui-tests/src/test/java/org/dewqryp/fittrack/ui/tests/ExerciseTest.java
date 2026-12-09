package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.ExercisesPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExerciseTest extends BaseTest {
    @Test
    void shouldDisplayExercisesPage(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);

        exercisesPage.open(ConfigReader.getProperty("base.url"));
        assertTrue(exercisesPage.isPageDisplayed());
        assertTrue(exercisesPage.getPageTitle().contains("Exercises"));
    }
}
