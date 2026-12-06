package com.ricepot.salesforce.tests;

import org.openqa.selenium.WebDriverException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.ricepot.salesforce.config.BaseTest;
import com.ricepot.salesforce.pages.LoginPage;

public class InvalidLoginTest extends BaseTest {
    @Test
    public void invalidCredentialsShouldDisplayLoginError() {
        try {
            LoginPage loginPage = new LoginPage(driver);
            String username = environmentValue(
                    "INVALID_SALESFORCE_USERNAME",
                    "invalid.user@example.invalid");
            String password = environmentValue(
                    "INVALID_SALESFORCE_PASSWORD",
                    "NotARealPassword-2026!");
            loginPage.enterUsername(username);
            loginPage.enterPassword(password);
            loginPage.submitLogin();
            Assert.assertFalse(
                    loginPage.waitForLoginError().isEmpty(),
                    "Invalid credentials should display a login error.");
        } catch (WebDriverException | IllegalStateException exception) {
            throw new AssertionError("The invalid-credentials scenario failed.", exception);
        }
    }

    @Test
    public void blankCredentialsShouldBeRejected() {
        try {
            LoginPage loginPage = new LoginPage(driver);
            loginPage.submitLogin();
            Assert.assertTrue(
                    loginPage.areBlankCredentialsRejectedByBrowser(),
                    "The browser should reject blank username and password fields.");
        } catch (WebDriverException | IllegalStateException exception) {
            throw new AssertionError("The blank-credentials scenario failed.", exception);
        }
    }

    private String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }
}
