package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {
    private final By dashboardTitle = By.cssSelector(".dashboard-welcome h1");
    private final By dashboardContent = By.cssSelector(".dashboard-page");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardDisplayed() {
        return isDisplayed(dashboardContent);
    }

    public String getDashboardTitle() {
        return getText(dashboardTitle);
    }
}
