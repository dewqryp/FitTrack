package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.ExercisesPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void shouldSearchExercisesByName(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);

        exercisesPage.open(ConfigReader.getProperty("base.url"));
        exercisesPage.searchExercise("Bench Press");
        exercisesPage.waitForExerciseCount(1);
        assertEquals(1, exercisesPage.getExerciseNames().size());
        assertTrue(exercisesPage.getExerciseNames().contains("Bench Press"));
    }

    @Test
    void shouldFilterExercisesByMuscleGroup(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);
        exercisesPage.open(ConfigReader.getProperty("base.url"));
        exercisesPage.selectMuscleGroup("Chest");
        exercisesPage.waitForExerciseCount(2);
        assertEquals(2, exercisesPage.getExerciseNames().size());
        List<String> exercises = exercisesPage.getMuscleGroups();
        assertTrue(exercises.stream().allMatch(exercise -> exercise.contains("Chest")));

    }

    @Test
    void shouldResetExerciseFilters(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);
        exercisesPage.open(ConfigReader.getProperty("base.url"));
        exercisesPage.waitForElementsToAppear();
        int initialCount = exercisesPage.getExerciseCount();
        exercisesPage.selectMuscleGroup("Chest");
        exercisesPage.waitForExerciseCount(2);
        assertEquals(2, exercisesPage.getExerciseCount());
        exercisesPage.resetFilters();
        exercisesPage.waitForExerciseCount(initialCount);
        assertEquals(initialCount, exercisesPage.getExerciseCount());
    }

    @Test
    void shouldResetExerciseFiltersWhenSearching(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);
        exercisesPage.open(ConfigReader.getProperty("base.url"));
        exercisesPage.waitForElementsToAppear();
        int initialCount = exercisesPage.getExerciseCount();
        exercisesPage.searchExercise("Queue");
        exercisesPage.waitForExerciseCount(0);
        assertTrue(exercisesPage.isEmptyStateDisplayed());
        exercisesPage.resetFilters();
        exercisesPage.waitForExerciseCount(initialCount);
        assertEquals(initialCount, exercisesPage.getExerciseCount());
    }

    @Test
    void shouldDisplayEmptyStateWhenNoExercisesFound(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(System.getenv("FITTRACK_TEST_EMAIL"), System.getenv("FITTRACK_TEST_PASSWORD"));
        assertTrue(loginPage.isRedirectedToDashboard());
        ExercisesPage exercisesPage = new ExercisesPage(driver);
        exercisesPage.open(ConfigReader.getProperty("base.url"));
        exercisesPage.waitForElementsToAppear();
        exercisesPage.searchExercise("Queue");
        exercisesPage.waitForExerciseCount(0);
        assertTrue(exercisesPage.isEmptyStateDisplayed());
    }

}
