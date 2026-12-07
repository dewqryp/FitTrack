package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.DashboardPage;
import org.dewqryp.fittrack.ui.pages.LoginPage;
import org.junit.jupiter.api.Test;

public class LoginTest extends BaseTest {
    @Test
    void shouldLogin(){
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);
        driver.get(ConfigReader.getProperty("base.url"));
        loginPage.login("pomidorkaniga228@gmail.com", "1245780p");
        
    }

}
