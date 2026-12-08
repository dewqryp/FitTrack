package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.DashboardPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.dewqryp.fittrack.ui.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class DashboardTest extends BaseTest {

    @Test
    @DisplayName("User should see dashboard after successful login")
    void shouldDisplayDashboardAfterLogin() {
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");

        assertNotNull(email, "FITTRACK_TEST_EMAIL must be configured");
        assertNotNull(password, "FITTRACK_TEST_PASSWORD must be configured");

        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login(email, password);

        assertTrue(dashboardPage.isDashboardDisplayed());
        assertEquals("Dashboard", dashboardPage.getDashboardTitle());
        assertTrue(driver.getCurrentUrl().endsWith("/dashboard"));
        assertTrue(dashboardPage.isWelcomeSectionDisplayed());
        assertFalse(dashboardPage.getPageTitle().isBlank());
        assertEquals(3, dashboardPage.getStatisticsCardsCount());
        assertEquals(2, dashboardPage.getDashboardSectionsCount());
    }

    @Test
    @DisplayName("New user should see empty dashboard")
    void shouldDisplayEmptyDashboardForNewUser() {
        RegisterPage registerPage = new RegisterPage(driver);
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        String email = "dashboard-" + UUID.randomUUID() + "@test.com";
        String password = "TestPass123!";

        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Dashboard", "Test", email, password);

        assertTrue(registerPage.isRedirectedToLogin());

        loginPage.login(email, password);
        assertTrue(dashboardPage.isDashboardDisplayed());
        assertTrue(driver.getCurrentUrl().endsWith("/dashboard"));
        

        assertEquals(2, dashboardPage.getEmptyStatesCount());
        assertEquals(
                List.of("No workouts yet", "No workout plans"),
                dashboardPage.getEmptyStateTitles()
        );
    }
}