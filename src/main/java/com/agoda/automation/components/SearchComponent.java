package com.agoda.automation.components;

import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Reusable search widget component.
 * Can be embedded in any page that contains the Agoda search bar
 * (HomePage, SearchResultsPage header, etc.)
 */
public class SearchComponent {

    private final WebDriver driver;

    // Locators
    private final By destinationInput = By.id("textInput");
    private final By suggestionsList = By.cssSelector("li[role='option']");
    private final By searchButtonXPath = By.xpath("//button[normalize-space(.)='SEARCH']");
    private final By searchButtonContains = By.xpath("//button[contains(@class,'bg-product-primary') and contains(.,'SEARCH')]");

    public SearchComponent(WebDriver driver) {
        this.driver = driver;
    }

    public void enterDestination(String destination) {
        WebElement input = WaitUtils.waitForClickability(driver, destinationInput, 20);
        input.click();
        input.clear();
        input.sendKeys(destination);
        LoggerUtils.info("[SearchComponent] Entered destination: " + destination);
    }

    public void selectSuggestion(int index) {
        List<WebElement> suggestions = WaitUtils.waitForAllVisibility(driver, suggestionsList, 15);
        if (index < suggestions.size()) {
            suggestions.get(index).click();
            LoggerUtils.info("[SearchComponent] Selected suggestion at index: " + index);
        } else {
            throw new RuntimeException("Suggestion index " + index + " out of range (found " + suggestions.size() + ")");
        }
    }

    public void selectFirstSuggestion() {
        selectSuggestion(0);
    }

    public void clickSearch() {
        // Try direct XPath click
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(searchButtonXPath));
            btn.click();
            LoggerUtils.info("[SearchComponent] Clicked SEARCH button");
            return;
        } catch (Exception e) {
            LoggerUtils.info("[SearchComponent] Direct search button not clickable, trying class-based");
        }

        // Try class-based
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(searchButtonContains));
            btn.click();
            LoggerUtils.info("[SearchComponent] Clicked SEARCH (class-based)");
            return;
        } catch (Exception e) {
            LoggerUtils.info("[SearchComponent] Class-based failed, pressing Escape and retrying");
        }

        // Escape + retry
        for (int i = 0; i < 3; i++) {
            try {
                driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
                WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.elementToBeClickable(searchButtonXPath));
                btn.click();
                LoggerUtils.info("[SearchComponent] Clicked SEARCH after Escape (attempt " + (i + 1) + ")");
                return;
            } catch (Exception ignored) {
            }
        }

        // JS fallback
        ((JavascriptExecutor) driver).executeScript(
            "var buttons = document.querySelectorAll('button');" +
            "for (var i = 0; i < buttons.length; i++) {" +
            "  if (buttons[i].textContent.trim() === 'SEARCH') { buttons[i].click(); return true; }" +
            "} return false;"
        );
        LoggerUtils.info("[SearchComponent] Clicked SEARCH via JavaScript");
    }

    public void search(String destination) {
        enterDestination(destination);
        selectFirstSuggestion();
        clickSearch();
    }
}
