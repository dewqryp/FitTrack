package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.*;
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
    private final By exercisesGrid = By.cssSelector(".exercises-grid");
    private final By addExerciseButton = By.cssSelector(".workout-form-card button[type='submit']");
    private final By planTitle = By.cssSelector(".workouts-header h1");
    private final By planExercisesTitle = By.cssSelector(".dashboard-section h2");
    private final By startWorkoutButton = By.xpath("//button[normalize-space()='Start workout']");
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
        click(addExerciseButton);

        wait.until(driver -> {
            boolean exerciseAdded = !driver.findElements(exerciseCard).isEmpty();
            boolean formInvalid = !(Boolean) ((JavascriptExecutor) driver).executeScript("return document.querySelector('.workout-form-card form').checkValidity();");
            return exerciseAdded || formInvalid;
        });
    }

    public boolean isStartWorkoutButtonDisabled() {
        WebElement button = find(startWorkoutButton);
        return !button.isEnabled();
    }

    public void cancelExerciseEditing(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        card.findElement(By.cssSelector(".plan-action.cancel")).click();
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

    private WebElement findExerciseCard(String exerciseName) {
        return driver.findElements(exerciseCard).stream().filter(card -> card.findElement(By.cssSelector("h3")).getText().equals(exerciseName))
                .findFirst().orElseThrow(() -> new AssertionError("Exercise not found: " + exerciseName));
    }

    public void cancelRemoval() {
        Alert alert = wait.until(
                org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent()
        );
        alert.dismiss();
    }

    public boolean isEditRepsInvalid(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        WebElement repsInput = card.findElements(
                By.cssSelector("form.workout-form input[type='number']")
        ).get(1);

        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valid === false;",
                repsInput
        );
    }

    public boolean isEditRestInvalid(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        WebElement restInput = card.findElements(
                By.cssSelector("form.workout-form input[type='number']")
        ).get(2);

        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valid === false;",
                restInput
        );
    }

    public void clickEditExercise(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        card.findElement(By.cssSelector(".plan-action.edit")).click();
    }

    public void editExerciseDetails(String exerciseName, String sets, String reps, String restSeconds, String order) {
        WebElement card = findExerciseCard(exerciseName);

        List<WebElement> fields = card.findElements(By.cssSelector("form.workout-form input[type='number']"));

        String[] values = {sets, reps, restSeconds, order};

        for (int i = 0; i < values.length; i++) {
            fields.get(i).clear();
            fields.get(i).sendKeys(values[i]);
        }
    }

    public void saveExerciseChanges(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        card.findElement(By.cssSelector(".plan-action.save")).click();
    }

    public String getExerciseTrainingDetails(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        WebElement details = card.findElement(By.cssSelector(".exercise-equipment"));

        String setsAndReps = details.findElement(By.cssSelector("strong")).getText();
        String rest = details.findElements(By.tagName("span")).get(0).getText();

        return setsAndReps + "\n" + rest;
    }


    public void removeExercise(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        card.findElement(By.cssSelector(".plan-action.delete")).click();
    }

    public void confirmRemoval() {
        Alert alert = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent());
        alert.accept();
    }

    public boolean isExerciseDisplayed(String exerciseName) {
        return driver.findElements(exerciseCard).stream().anyMatch(card -> card.findElement(By.cssSelector("h3"))
                .getText().equals(exerciseName));
    }

    public boolean isExercisesGridDisplayed() {
        return !driver.findElements(exercisesGrid).isEmpty();
    }

    public boolean isExerciseAvailable(String exerciseName) {
        Select select = new Select(find(exerciseSelect));
        return select.getOptions().stream().anyMatch(option -> option.getText().equals(exerciseName));
    }

    private boolean isFieldInvalid(String selector) {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return document.querySelector(arguments[0]).validity.valid === false;",
                selector
        );
    }

    public boolean isEditOrderInvalid(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        WebElement orderInput = card.findElements(
                By.cssSelector("form.workout-form input[type='number']")
        ).get(3);

        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valid === false;",
                orderInput
        );
    }

    public boolean isEditFormDisplayed(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);

        return !card.findElements(
                By.cssSelector("form.workout-form")
        ).isEmpty();
    }

    public void startWorkout() {
        click(startWorkoutButton);
    }


    public boolean isSetsInvalid() {
        return isFieldInvalid("#exercise-sets");
    }

    public boolean isRepsInvalid() {
        return isFieldInvalid("#exercise-reps");
    }

    public boolean isRestInvalid() {
        return isFieldInvalid("#exercise-rest");
    }

    public boolean isAddExerciseButtonDisabled() {
        WebElement button = find(By.cssSelector(".workout-form-card button[type='submit']"));
        return !button.isEnabled();
    }

    public String getPlanTitle() {
        return getText(planTitle);
    }

    public String getPlanExercisesTitle() {
        return getText(planExercisesTitle);
    }

    public String getSelectedExercise() {
        return new Select(find(exerciseSelect)).getFirstSelectedOption().getText();
    }

    public boolean isEditSetsInvalid(String exerciseName) {
        WebElement card = findExerciseCard(exerciseName);
        WebElement setsInput = card.findElement(
                By.cssSelector("form.workout-form input[type='number']")
        );

        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valid === false;",
                setsInput
        );
    }

    public void clickBackToPlans() {
        click(By.xpath("//button[contains(normalize-space(), 'Back to plans')]"));
    }

    public String getSetsValue() {
        return find(exerciseSets).getAttribute("value");
    }

    public String getRepsValue() {
        return find(exerciseReps).getAttribute("value");
    }

    public String getRestValue() {
        return find(exerciseRest).getAttribute("value");
    }

    public boolean isAddExerciseButtonDisplayed(){
        return isDisplayed(addExerciseButton);
    }

    public boolean isExerciseSelectDisplayed(){
        return isDisplayed(exerciseSelect);
    }

    public boolean isExerciseSetsDisplayed(){
        return isDisplayed(exerciseSets);
    }

    public boolean isExerciseRepsDisplayed(){
        return isDisplayed(exerciseReps);
    }

    public boolean isExerciseRestDisplayed(){
        return isDisplayed(exerciseRest);
    }
}
