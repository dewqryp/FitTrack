package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class WorkoutPlanExercisesPage extends BasePage {

    private final By exerciseSelect = By.cssSelector("#exercise-select");
    private final By exerciseSets = By.cssSelector("#exercise-sets");
    private final By exerciseReps = By.cssSelector("#exercise-reps");
    private final By exerciseRest = By.cssSelector("#exercise-rest");
    private final By exerciseCard =  By.cssSelector(".exercises-grid .exercise-card");
    private final By successMessage = By.cssSelector(".workout-message.success");
    private final By emptyDashboard = By.cssSelector(".dashboard-empty");


    public WorkoutPlanExercisesPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl, String planId) {
        driver.get(baseUrl + "/workouts/" + planId);
    }

    public void selectExercise(String exerciseName) {
        new Select(find(exerciseSelect)).selectByVisibleText(exerciseName);
    }

    public void enterSets(String sets) {
        type(exerciseSets, sets);
    }

    public void enterReps(String reps) {
        type(exerciseReps, reps);
    }

    public void enterRest(String restSeconds) {
        type(exerciseRest, restSeconds);
    }

    public void addExercise() {
        click(By.cssSelector(".workout-form-card button[type='submit']"));
    }

    public List<String> getExerciseNames() {
        return driver.findElements(exerciseCard).stream().map(card -> card.findElement(By.cssSelector("h3")).getText()).toList();
    }

    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(successMessage);
    }

    public String getSuccessMessage() {
        return getText(successMessage);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyDashboard);
    }
}
