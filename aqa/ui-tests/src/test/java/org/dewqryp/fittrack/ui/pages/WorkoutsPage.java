package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WorkoutsPage extends BasePage {

    private final By workoutsPage = By.cssSelector(".workouts-page");
    private final By pageTitle = By.cssSelector(".workouts-header h1");
    private final By createPlanForm = By.cssSelector(".workout-form-card");
    private final By planNameInput = By.cssSelector("#plan-name");
    private final By planDescriptionInput = By.cssSelector("#plan-description");
    private final By createPlanButton = By.cssSelector(".workout-form-card button[type='submit']");
    private final By  workoutMessage = By.cssSelector(".workout-message");
    private final By workoutErrorMessage = By.cssSelector(".workout-message.error");
    private final By workoutSuccessMessage = By.cssSelector(".workout-message.success");
    private final By emptyState = By.cssSelector(".dashboard-empty");
    private final By plansGrid = By.cssSelector(".plans-grid");
    private final By planCard =  By.cssSelector(".plan-card");
    private final By planCardTitle = By.cssSelector(".plan-card h3");
    private final By planCardDescription = By.cssSelector(".plan-card p");
    private final By editButton = By.xpath("//button[text()='Edit']");
    private final By deleteButton = By.cssSelector(".plan-action.delete");
    private final By saveButton = By.cssSelector(".plan-action.save");
    private final By cancelButton = By.cssSelector(".plan-action.cancel");
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    private final By editWorkoutForm = By.cssSelector(".edit-workout-form");
    public WorkoutsPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl){
        driver.get(baseUrl + "/workouts");
    }

    public void enterPlanName(String planName){
        type(planNameInput, planName);
    }

    public void enterPlanDescription(String planDescription){
        type(planDescriptionInput, planDescription);
    }

    public void clickCreatePlanButton(){
        click(createPlanButton);
    }

    public void createPlan(String planName, String planDescription){
        enterPlanName(planName);
        enterPlanDescription(planDescription);
        clickCreatePlanButton();
    }

    public String getSuccessMessage(){
         return getText(workoutSuccessMessage);
    }

    public String getErrorMessage(){
          return getText(workoutErrorMessage);
    }

    public boolean isPageDisplayed() {
        return isDisplayed(workoutsPage);
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getPlanCardsCount() {
        return driver.findElements(planCard).size();
    }

    public void waitUntilPlansAreDisplayed() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(plansGrid));
    }

    public void cancelEditPlan() {
        WebElement card = wait.until(driver ->
                driver.findElements(planCard).stream().filter(element -> !element.findElements(By.cssSelector("[id^='edit-name-']")).isEmpty())
                        .findFirst().orElse(null)
        );

        card.findElement(By.cssSelector(".plan-action.cancel")).click();
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyState);
    }

    private WebElement getPlanCardByName(String planName) {
        return wait.until(driver ->
                driver.findElements(planCard).stream().filter(card -> card.findElement(By.cssSelector("h3"))
                                .getText().equals(planName))
                        .findFirst().orElse(null)
        );
    }

    public void editPlan(String currentName, String newName, String newDescription) {
        WebElement card = getPlanCardByName(currentName);
        card.findElement(By.xpath(".//button[normalize-space()='Edit']")).click();
        WebElement nameInput = card.findElement(By.cssSelector("[id^='edit-name-']"));
        WebElement descriptionInput = card.findElement(By.cssSelector("[id^='edit-description-']"));
        nameInput.clear();
        nameInput.sendKeys(newName);
        descriptionInput.clear();
        descriptionInput.sendKeys(newDescription);

        card.findElement(By.cssSelector(".plan-action.save")).click();
    }

    public void deletePlan(String planName){
        WebElement card = getPlanCardByName(planName);
        card.findElement(By.xpath(".//button[normalize-space()='Delete']")).click();
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    public void startEditPlan(String planName) {
        WebElement card = getPlanCardByName(planName);
        card.findElement(By.xpath(".//button[normalize-space()='Edit']")).click();
    }

    public void cancelDeletePlan(String planName) {
        WebElement card = getPlanCardByName(planName);

        card.findElement(By.cssSelector(".plan-action.delete")).click();

        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().dismiss();
    }

    public List<String> getPlanNames() {
        return driver.findElements(planCardTitle)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    public List<String> getPlanDescriptions() {
        return driver.findElements(planCardDescription)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    public void manageExercises(String planName) {
        WebElement card = getPlanCardByName(planName);

        card.findElement(By.xpath(".//button[normalize-space()='Manage exercises']")).click();
    }

    public String getEditingPlanName() {
        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".plan-card [id^='edit-name-']")
                )
        );

        return input.getAttribute("value");
    }

    public String getEditingPlanDescription() {
        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".plan-card [id^='edit-description-']")
                )
        );

        return input.getAttribute("value");
    }

    public String getPlanNameInputValue() {
        return find(planNameInput).getAttribute("value");
    }

    public String getPlanDescriptionInputValue() {
        return find(planDescriptionInput).getAttribute("value");
    }

    public boolean isCreatePlanFormDisplayed(){
        return isDisplayed(createPlanForm);
    }

    public boolean isEditWorkoutFormDisplayed() {
        return driver.findElements(editWorkoutForm)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public boolean isPlanNameInputDisplayed(){
        return isDisplayed(planNameInput);
    }

    public boolean isPlanDescriptionInputDisplayed(){
        return isDisplayed(planDescriptionInput);
    }

    public boolean isCreatePlanButtonDisplayed(){
        return isDisplayed(createPlanButton);
    }

}
