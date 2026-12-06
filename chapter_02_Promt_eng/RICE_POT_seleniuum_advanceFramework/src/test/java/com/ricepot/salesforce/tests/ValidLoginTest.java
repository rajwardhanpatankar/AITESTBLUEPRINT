package com.ricepot.salesforce.tests;

import org.openqa.selenium.WebDriverException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.ricepot.salesforce.config.BaseTest;
import com.ricepot.salesforce.pages.LoginPage;

public class ValidLoginTest extends BaseTest {
    @Test
    public void validCredentialsShouldOpenSalesforce() {
        try {
            LoginPage loginPage = new LoginPage(driver);
            loginPage.enterUsername(requiredEnvironmentValue("SALESFORCE_USERNAME"));
            loginPage.enterPassword(requiredEnvironmentValue("SALESFORCE_PASSWORD"));
            loginPage.submitLogin();
            loginPage.waitForSuccessfulLogin();
            Assert.assertFalse(
                    driver.getCurrentUrl().contains("login.salesforce.com"),
                    "Successful authentication should navigate away from the Salesforce login page.");
        } catch (WebDriverException | IllegalStateException exception) {
            throw new AssertionError("The valid Salesforce login flow failed.", exception);
        }
    }

    @Test
    public void rememberMeCanBeSelectedAndCleared() {
        try {
            LoginPage loginPage = new LoginPage(driver);
            loginPage.setRememberMe(true);
            Assert.assertTrue(loginPage.isRememberMeSelected(), "Remember me should be selected.");
            loginPage.setRememberMe(false);
            Assert.assertFalse(loginPage.isRememberMeSelected(), "Remember me should be cleared.");
        } catch (WebDriverException | IllegalStateException exception) {
            throw new AssertionError("The remember-me control could not be verified.", exception);
        }
    }
}
