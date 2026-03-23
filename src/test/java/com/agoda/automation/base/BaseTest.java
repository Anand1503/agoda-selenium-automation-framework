package com.agoda.automation.base;

import com.agoda.automation.config.ConfigReader;
import com.agoda.automation.factory.DriverFactory;
import com.agoda.automation.utils.LoggerUtils;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.util.ArrayList;
import java.util.Set;

/**
 * BaseTest with proper driver lifecycle and tab cleanup.
 * Ensures test isolation: each test gets a fresh browser, and all
 * extra tabs are closed on teardown.
 */
public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.getProperty("browser", "chrome");
        String baseUrl = ConfigReader.getProperty("base.url");

        LoggerUtils.info("Initializing " + browser + " browser [Thread: "
                + Thread.currentThread().getId() + "]");
        driver = DriverFactory.initDriver(browser);

        LoggerUtils.info("Navigating to: " + baseUrl);
        driver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) {
                // Close any extra tabs opened during the test
                Set<String> handles = driver.getWindowHandles();
                if (handles.size() > 1) {
                    String originalHandle = new ArrayList<>(handles).get(0);
                    for (String handle : handles) {
                        if (!handle.equals(originalHandle)) {
                            driver.switchTo().window(handle);
                            driver.close();
                            LoggerUtils.info("Closed extra tab: " + handle);
                        }
                    }
                    driver.switchTo().window(originalHandle);
                }
            }
        } catch (Exception e) {
            LoggerUtils.warn("Error closing extra tabs: " + e.getMessage());
        } finally {
            LoggerUtils.info("Closing browser [Thread: " + Thread.currentThread().getId() + "]");
            DriverFactory.quitDriver();
        }
    }
}
