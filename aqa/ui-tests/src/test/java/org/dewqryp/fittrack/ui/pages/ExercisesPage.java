package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;


public class ExercisesPage extends BasePage {

    public ExercisesPage(WebDriver driver) {
        super(driver);
    }

    private final By pageContainer = By.cssSelector(".exercises-page");
    private final By pageTitle = By.cssSelector(".workouts-header h1");

    private final By exerciseCards = By.cssSelector(".exercise-card");
    private final By exerciseNames = By.cssSelector(".exercise-card h3");
    private final By exerciseDescriptions = By.cssSelector(".exercise-card p");
    private final By muscleGroups = By.cssSelector(".exercise-muscle");
    private final By equipment = By.cssSelector(".exercise-equipment strong");

    private final By searchInput = By.cssSelector(".exercise-search");
    private final By muscleFilter = By.cssSelector(".exercise-select");
    private final By resetFiltersButton = By.cssSelector(".filter-reset");

    private final By emptyState = By.cssSelector(".dashboard-empty");
    private final By loadingMessage = By.cssSelector(".dashboard-loading");
    private final By errorMessage = By.cssSelector(".dashboard-error");
    private final By exerciseCount = By.cssSelector(".section-heading p");

    public boolean isPageDisplayed() {
        return isDisplayed(pageContainer);
    }

    public void open(String baseUrl){
        driver.get(baseUrl + "/exercises");
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public List<String> getExerciseNames() {
        return driver.findElements(exerciseNames).stream().map(WebElement::getText).toList();
    }

    public List<String> getExerciseDescriptions() {
        return driver.findElements(exerciseDescriptions).stream().map(WebElement::getText).toList();
    }

    public List<String> getMuscleGroups() {
        return driver.findElements(muscleGroups).stream().map(WebElement::getText).toList();
    }

    public List<String> getEquipmentNames() {
        return driver.findElements(equipment).stream().map(WebElement::getText).toList();
    }

    public int getExerciseCount() {
        return driver.findElements(exerciseCards).size();
    }

    public void searchExercise(String searchText) {
        type(searchInput, searchText);
    }

    public void waitForExerciseCount(int expectedCount) {
        wait.until(ExpectedConditions.numberOfElementsToBe(exerciseCards, expectedCount));
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public boolean isLoadingDisplayed() {
        return isDisplayed(loadingMessage);
    }


    public void waitForElementsToAppear() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(exerciseCards));
    }

    public void selectMuscleGroup(String muscleGroup){
        new Select(find(muscleFilter)).selectByVisibleText(muscleGroup);
    }

    public void resetFilters() {
        click(resetFiltersButton);
    }

    public String getExerciseCountText() {
        return getText(exerciseCount);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyState);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

}
