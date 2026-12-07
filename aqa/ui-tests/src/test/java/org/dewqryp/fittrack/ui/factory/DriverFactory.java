package org.dewqryp.fittrack.ui.factory;

import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.ie.InternetExplorerDriver;

public class DriverFactory {
    private DriverFactory() {}

    public static WebDriver createDriver() {
        String browser = ConfigReader.getProperty("browser");
        return switch (browser.toLowerCase()) {
            case "chrome" -> new ChromeDriver();
            case "firefox" -> new FirefoxDriver();
            case "ie" -> new InternetExplorerDriver();
            default -> throw new RuntimeException("Browser not supported");
        };
    }
}
