package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {
    private final By firstNameInput = By.id("firstName");
    private final By lastNameInput = By.id("lastName");
    private final By emailInput = By.id("registerEmail");
    private final By passwordInput = By.id("registerPassword");
    private final By errorMessage = By.cssSelector(".form-error");
    private final By submitButton = By.cssSelector("button[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
    }

    public void enterFirstName(String firstName) {
        type(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {
        type(lastNameInput, lastName);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void clickRegister() {
        click(submitButton);
    }

    public void register(String firstName, String lastName, String email, String password) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        clickRegister();
    }

    public boolean isEmailInvalid() {
        WebElement emailInput = driver.findElement(By.id("registerEmail"));

        return !((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", emailInput).equals(true);
    }

    public boolean isFirstNameInvalid() {
        WebElement firstNameInput = driver.findElement(By.id("firstName"));

        return !Boolean.parseBoolean(String.valueOf(((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", firstNameInput)));
    }

    public boolean isLastNameInvalid() {
        WebElement lastNameInput = driver.findElement(By.id("lastName"));

        return !Boolean.parseBoolean(String.valueOf(((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", lastNameInput)));
    }

    public boolean isPasswordInvalid() {
        WebElement passwordInput = driver.findElement(By.id("registerPassword"));

        return !Boolean.parseBoolean(String.valueOf(((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", passwordInput)));
    }

    public String getPasswordValue() {
        return driver.findElement(By.id("registerPassword"))
                .getAttribute("value");
    }

    public boolean isRedirectedToLogin() {
        return wait.until(ExpectedConditions.urlContains("/login"));
    }

    public String  getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }
}
