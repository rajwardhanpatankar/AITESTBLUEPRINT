package com.ricepot.salesforce.config;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

import io.github.bonigarcia.wdm.WebDriverManager;

public abstract class BaseTest {
    protected WebDriver driver;
    private String loginUrl;

    @BeforeTest(alwaysRun = true)
    public void loadConfiguration() {
        loginUrl = environmentValue(
                "SALESFORCE_LOGIN_URL",
                "https://login.salesforce.com/?locale=in");
        if (!loginUrl.startsWith("https://")) {
            throw new IllegalStateException("Salesforce login URL must use HTTPS.");
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        try {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-notifications", "--disable-popup-blocking");
            if (Boolean.parseBoolean(System.getenv("HEADLESS"))) {
                options.addArguments("--headless=new");
            }
            driver = new ChromeDriver(options);
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().window().maximize();
            driver.get(loginUrl);
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Unable to start the Salesforce browser session.", exception);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (WebDriverException exception) {
                throw new IllegalStateException("Unable to close the browser session.", exception);
            }
        }
    }

    protected String requiredEnvironmentValue(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Required environment variable is not set: " + name);
        }
        return value;
    }

    private String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }
}
