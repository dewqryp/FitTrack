package org.dewqryp.fittrack.ui.pages;

import org.dewqryp.fittrack.ui.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DashboardPage extends BasePage {
    private final By dashboardTitle = By.cssSelector(".dashboard-welcome h1");
    private final By dashboardContent = By.cssSelector(".dashboard-page");
    private final By welcomeSection = By.cssSelector(".dashboard-welcome");
    private final By statisticsCards = By.cssSelector(".stats-grid .stat-card");
    private final By dashboardSections = By.cssSelector(".dashboard-page > .dashboard-section");
    private final By emptyStates = By.cssSelector(".dashboard-empty");
    private final By emptyStateTitles = By.cssSelector(".dashboard-empty h3");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardDisplayed() {
        return isDisplayed(dashboardContent);
    }

    public String getDashboardTitle() {
        return getText(dashboardTitle);
    }

    public boolean isWelcomeSectionDisplayed() {
        return isDisplayed(welcomeSection);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public int getStatisticsCardsCount() {
        return driver.findElements(statisticsCards).size();
    }

    public int getDashboardSectionsCount() {
        return driver.findElements(dashboardSections).size();
    }

    public int getEmptyStatesCount() {
        return driver.findElements(emptyStates).size();
    }

    public List<String> getEmptyStateTitles() {
        return driver.findElements(emptyStateTitles)
                .stream()
                .map(WebElement::getText)
                .toList();
    }
}
