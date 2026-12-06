package com.ricepot.salesforce.pages;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    private static final String LOGIN_ERROR_XPATH =
            "//*[(@role='alert' or contains(@class,'errorMsg') or contains(@class,'loginError')) and normalize-space(.)!='']";
    private static final String REMEMBER_ME_XPATH =
            "//label[normalize-space(.)='Remember me']//input[@type='checkbox']"
                    + " | //label[normalize-space(.)='Remember me']/preceding-sibling::input[@type='checkbox']"
                    + " | //label[normalize-space(.)='Remember me']/following-sibling::input[@type='checkbox']";

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(xpath = "//input[@type='email']")
    private WebElement username;

    @FindBy(xpath = "//input[@type='password']")
    private WebElement password;

    @FindBy(xpath = "//input[@type='submit' and (translate(@value,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='log in')]"
            + " | //button[translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='log in']")
    private WebElement loginButton;

    @FindBy(xpath = REMEMBER_ME_XPATH)
    private WebElement rememberMe;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
    }

    public void enterUsername(String value) {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOf(username));
            field.clear();
            field.sendKeys(value);
        } catch (WebDriverException exception) {
            throw operationFailure("enter username", exception);
        }
    }

    public void enterPassword(String value) {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOf(password));
            field.clear();
            field.sendKeys(value);
        } catch (WebDriverException exception) {
            throw operationFailure("enter password", exception);
        }
    }

    public void submitLogin() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
        } catch (WebDriverException exception) {
            throw operationFailure("submit login", exception);
        }
    }

    public void setRememberMe(boolean selected) {
        try {
            WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(rememberMe));
            if (checkbox.isSelected() != selected) {
                checkbox.click();
            }
        } catch (WebDriverException exception) {
            throw operationFailure("set remember-me option", exception);
        }
    }

    public boolean isRememberMeSelected() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(rememberMe)).isSelected();
        } catch (WebDriverException exception) {
            throw operationFailure("read remember-me state", exception);
        }
    }

    public boolean areBlankCredentialsRejectedByBrowser() {
        try {
            Boolean usernameValid = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].checkValidity();", username);
            Boolean passwordValid = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].checkValidity();", password);
            return Boolean.FALSE.equals(usernameValid) && Boolean.FALSE.equals(passwordValid);
        } catch (WebDriverException exception) {
            throw operationFailure("validate blank credentials", exception);
        }
    }

    public String waitForLoginError() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(LOGIN_ERROR_XPATH)))
                    .getText()
                    .trim();
        } catch (TimeoutException exception) {
            throw operationFailure("wait for login error", exception);
        }
    }

    public void waitForSuccessfulLogin() {
        try {
            wait.until(currentDriver ->
                    !currentDriver.getCurrentUrl().toLowerCase(Locale.ROOT).contains("login.salesforce.com"));
        } catch (TimeoutException exception) {
            throw operationFailure("wait for successful login redirect", exception);
        }
    }

    private IllegalStateException operationFailure(String operation, WebDriverException exception) {
        return new IllegalStateException("Unable to " + operation + ".", exception);
    }
}
