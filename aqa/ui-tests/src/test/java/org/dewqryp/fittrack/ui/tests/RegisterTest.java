package org.dewqryp.fittrack.ui.tests;

import org.dewqryp.fittrack.ui.base.BaseTest;
import org.dewqryp.fittrack.ui.config.ConfigReader;
import org.dewqryp.fittrack.ui.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RegisterTest extends BaseTest {
    @Test
    void shouldRegisterUser(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", generateEmail("test"), "password");
        assertTrue(registerPage.isRedirectedToLogin(), "User should be redirected to login");
    }

    @Test
    @DisplayName("User cannot register with already existing email")
    void shouldNotRegisterUserWithAlreadyExistingEmail(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", System.getenv("FITTRACK_TEST_EMAIL"), "password");
        assertTrue(registerPage.isErrorMessageDisplayed());
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertEquals("Email already exists", registerPage.getErrorMessage());
    }

    @Test
    @DisplayName("User cannot register with invalid email")
    void shouldNotRegisterUserWithInvalidEmail(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", "invalid-email", "password");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isEmailInvalid());
    }

    @Test
    @DisplayName("User cannot register without first name")
    void shouldNotRegisterUserWithoutFirstName(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("", "Test", generateEmail("test"), "password");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isFirstNameInvalid());
    }

    @Test
    @DisplayName("User cannot register without last name")
    void shouldNotRegisterUserWithoutLastName(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "", generateEmail("test"), "password");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isLastNameInvalid());
    }

    @Test
    @DisplayName("User cannot register without email")
    void shouldNotRegisterUserWithoutEmail(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", "", "password");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isEmailInvalid());
    }

    @Test
    @DisplayName("User cannot register without password")
    void shouldNotRegisterUserWithoutPassword(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", generateEmail("test"), "");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isPasswordInvalid());
    }

    @Test
    @DisplayName("User cannot register with password less than 8 symbols length")
    void shouldNotRegisterUserWithShortPassword(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", generateEmail("test"), "1234567");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertTrue(registerPage.isPasswordInvalid());
    }

    @Test
    @DisplayName("User cannot register with password more than 50 symbols length")
    void shouldNotRegisterUserWithLongPassword(){
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(ConfigReader.getProperty("base.url"));
        registerPage.register("Test", "Test", generateEmail("test"), "A".repeat(51));
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertEquals(50, registerPage.getPasswordValue().length());
    }

    private String generateEmail(String prefix){
        return prefix + UUID.randomUUID() + "@test.com";
    }
}
