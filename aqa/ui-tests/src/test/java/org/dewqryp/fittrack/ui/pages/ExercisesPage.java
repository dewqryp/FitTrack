package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ExercisePage extends BasePage {

    public ExercisePage(WebDriver driver) {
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
}
