package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.DashboardPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

}
