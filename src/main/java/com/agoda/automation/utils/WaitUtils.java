package com.agoda.automation.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WaitUtils {

    private static final int DEFAULT_TIMEOUT = 15;

    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, DEFAULT_TIMEOUT);
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickability(WebDriver driver, By locator) {
        return waitForClickability(driver, locator, DEFAULT_TIMEOUT);
    }

    public static WebElement waitForClickability(WebDriver driver, By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return waitForPresence(driver, locator, DEFAULT_TIMEOUT);
    }

    public static WebElement waitForPresence(WebDriver driver, By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static List<WebElement> waitForAllVisibility(WebDriver driver, By locator) {
        return waitForAllVisibility(driver, locator, DEFAULT_TIMEOUT);
    }

    public static List<WebElement> waitForAllVisibility(WebDriver driver, By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean waitForUrlContains(WebDriver driver, String urlFragment) {
        return waitForUrlContains(driver, urlFragment, DEFAULT_TIMEOUT);
    }

    public static boolean waitForUrlContains(WebDriver driver, String urlFragment, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits for the page to fully load by checking document.readyState === 'complete'.
     * Integrates into critical page transitions for stability.
     */
    public static void waitForPageLoadComplete(WebDriver driver) {
        waitForPageLoadComplete(driver, DEFAULT_TIMEOUT);
    }

    public static void waitForPageLoadComplete(WebDriver driver, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(d -> {
            String readyState = ((org.openqa.selenium.JavascriptExecutor) d)
                    .executeScript("return document.readyState").toString();
            return "complete".equals(readyState);
        });
    }

    /**
     * Waits for any active jQuery AJAX requests to complete.
     * Safe to call even if jQuery is not present.
     */
    public static void waitForAjaxComplete(WebDriver driver) {
        waitForAjaxComplete(driver, DEFAULT_TIMEOUT);
    }

    public static void waitForAjaxComplete(WebDriver driver, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(d -> {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) d;
            Boolean jQueryActive = (Boolean) js.executeScript(
                    "return (typeof jQuery === 'undefined') ? true : jQuery.active === 0");
            return jQueryActive != null && jQueryActive;
        });
    }
}

