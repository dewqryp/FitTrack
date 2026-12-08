package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.DashboardPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginTest extends BaseTest {
    @Test
    @DisplayName("Login user with correct credentials")
    void shouldLogin(){
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        String password = System.getenv("FITTRACK_TEST_PASSWORD");
        loginPage.login(email, password);
        assertTrue(dashboardPage.isDashboardDisplayed());
        assertEquals("Dashboard", dashboardPage.getDashboardTitle());
    }
    @Test
    @DisplayName("Cannot login user with invalid password")
    void shouldNotLoginWithInvalidPassword(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        String email = System.getenv("FITTRACK_TEST_EMAIL");
        loginPage.login(email, "wrong-password");
        assertTrue(loginPage.isErrorMessageDisplayed());
        assertEquals("Invalid username or password", loginPage.getErrorMessage());
        assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    @Test
    void shouldNotLoginWithNonExistingEmail(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(ConfigReader.getProperty("base.url"));
        loginPage.login("nonexisting@example.com", "password");
        assertTrue(driver.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isErrorMessageDisplayed());
        assertEquals("Invalid username or password", loginPage.getErrorMessage());
    }
}
