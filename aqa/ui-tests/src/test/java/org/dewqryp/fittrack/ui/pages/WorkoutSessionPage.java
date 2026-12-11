package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class WorkoutSessionPage extends BasePage {

    private final By workoutPlanTitle = By.cssSelector(".workouts-header h1");
    private final By restTimerTitle = By.cssSelector(".rest-timer-heading h2");
    private final By restTimerDisplay =  By.cssSelector(".rest-timer-display");
    private final By selectRestTime = By.cssSelector("select[aria-label='Rest duration']");
    private final By startButton = By.xpath("//button[normalize-space()='Start']");
    private final By finishButton = By.xpath("//button[normalize-space()='Finish workout']");
    private final By workoutCards= By.cssSelector(".workout-form-card");
    private final By recordSetButton = By.xpath("//button[normalize-space()='+ Record set']");
    public WorkoutSessionPage(WebDriver driver) {
        super(driver);
    }

    public String getWorkoutPlanTitle(){
        return getText(workoutPlanTitle);
    }

    public boolean isRestTimerDisplayed(){
        return isDisplayed(restTimerDisplay);
    }

    public boolean isStartButtonDisplayed(){
        return isDisplayed(startButton);
    }

    public boolean isFinishButtonDisplayed(){
        return isDisplayed(finishButton);
    }

    public int getWorkoutCardsCount(){
        return driver.findElements(workoutCards).size();
    }

    public void selectRestDuration(String duration){
        new Select(find(selectRestTime)).selectByValue(duration);
    }

    public void finishSession(){
        click(finishButton);
        driver.switchTo().alert().accept();
    }

    public String getSelectedRestTime(){
        return new Select(find(selectRestTime)).getFirstSelectedOption().getAttribute("value");
    }
}
