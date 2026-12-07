package org.dewqryp.fittrack.ui.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class DriverFactory {
    private DriverFactory() {}

    public static WebDriver createDriver() {
        return new ChromeDriver();
    }
}
