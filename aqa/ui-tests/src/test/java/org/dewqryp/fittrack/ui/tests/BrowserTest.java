package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BrowserTest extends BaseTest {
    @Test
    void shouldLaunchBrowser() {
        assertNotNull(driver);
    }

    @Test
    void shouldReturnBrowser() {
        assertEquals("chrome", ConfigReader.getProperty("browser"));
    }
}
