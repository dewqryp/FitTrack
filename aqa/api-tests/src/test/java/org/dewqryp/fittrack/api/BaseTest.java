package org.dewqryp.fittrack.api;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.junit.jupiter.api.BeforeAll;
import io.qameta.allure.restassured.AllureRestAssured;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class BaseTest {
    @BeforeAll
    public static void setup() {
        Properties config = loadConfig();
        RestAssured.baseURI = config.getProperty("base.url");
        RestAssured.basePath = config.getProperty("base.path");
    }
    private static Properties loadConfig() {
        Properties properties = new Properties();
        try (InputStream stream = BaseTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if(stream == null){
                throw new IllegalStateException("Failed to load config.properties");
            }
            properties.load(stream);
            return properties;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }
}
