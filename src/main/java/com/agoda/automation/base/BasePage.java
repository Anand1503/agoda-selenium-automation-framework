package com.agoda.automation.base;

import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class BasePage {

    private static final int DEFAULT_RETRY = 3;
    private static final long RETRY_PAUSE_MS = 500;

    protected WebDriver driver;

    public BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void click(By locator) {
        WebElement element = WaitUtils.waitForClickability(driver, locator);
        element.click();
        LoggerUtils.info("Clicked element: " + locator);
    }

    protected void sendKeys(By locator, String text) {
        WebElement element = WaitUtils.waitForVisibility(driver, locator);
        element.clear();
        element.sendKeys(text);
        LoggerUtils.info("Entered text '" + text + "' in element: " + locator);
    }

    protected String getText(By locator) {
        WebElement element = WaitUtils.waitForVisibility(driver, locator);
        String text = element.getText();
        LoggerUtils.info("Retrieved text '" + text + "' from element: " + locator);
        return text;
    }

    protected boolean isDisplayed(By locator) {
        try {
            return WaitUtils.waitForVisibility(driver, locator).isDisplayed();
        } catch (Exception e) {
            LoggerUtils.warn("Element not displayed: " + locator);
            return false;
        }
    }

    protected List<WebElement> getElements(By locator) {
        return WaitUtils.waitForAllVisibility(driver, locator);
    }

    protected void scrollToElement(By locator) {
        WebElement element = WaitUtils.waitForPresence(driver, locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        LoggerUtils.info("Scrolled to element: " + locator);
    }

    protected void clickWithJS(By locator) {
        WebElement element = WaitUtils.waitForPresence(driver, locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        LoggerUtils.info("JS clicked element: " + locator);
    }

    protected void switchToNewTab() {
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());
        if (tabs.size() > 1) {
            driver.switchTo().window(tabs.get(tabs.size() - 1));
            LoggerUtils.info("Switched to new tab: " + driver.getTitle());
        }
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ==================== SAFE METHODS WITH RETRY ====================

    protected void safeClick(By locator) {
        safeClick(locator, DEFAULT_RETRY);
    }

    protected void safeClick(By locator, int maxRetries) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                WebElement element = WaitUtils.waitForClickability(driver, locator);
                element.click();
                LoggerUtils.info("Safe clicked element: " + locator);
                return;
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                LoggerUtils.warn("safeClick attempt " + attempt + "/" + maxRetries + " failed for: " + locator + " — " + e.getClass().getSimpleName());
                if (attempt == maxRetries) {
                    LoggerUtils.error("safeClick exhausted all retries for: " + locator);
                    throw e;
                }
                pause(RETRY_PAUSE_MS);
            }
        }
    }

    protected void safeSendKeys(By locator, String text) {
        safeSendKeys(locator, text, DEFAULT_RETRY);
    }

    protected void safeSendKeys(By locator, String text, int maxRetries) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                WebElement element = WaitUtils.waitForVisibility(driver, locator);
                element.clear();
                element.sendKeys(text);
                LoggerUtils.info("Safe entered text '" + text + "' in: " + locator);
                return;
            } catch (StaleElementReferenceException e) {
                LoggerUtils.warn("safeSendKeys attempt " + attempt + "/" + maxRetries + " failed for: " + locator);
                if (attempt == maxRetries) {
                    LoggerUtils.error("safeSendKeys exhausted all retries for: " + locator);
                    throw e;
                }
                pause(RETRY_PAUSE_MS);
            }
        }
    }

    protected String safeGetText(By locator) {
        return safeGetText(locator, DEFAULT_RETRY);
    }

    protected String safeGetText(By locator, int maxRetries) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                WebElement element = WaitUtils.waitForVisibility(driver, locator);
                String text = element.getText();
                LoggerUtils.info("Safe retrieved text '" + text + "' from: " + locator);
                return text;
            } catch (StaleElementReferenceException e) {
                LoggerUtils.warn("safeGetText attempt " + attempt + "/" + maxRetries + " failed for: " + locator);
                if (attempt == maxRetries) {
                    LoggerUtils.error("safeGetText exhausted all retries for: " + locator);
                    throw e;
                }
                pause(RETRY_PAUSE_MS);
            }
        }
        return "";
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
