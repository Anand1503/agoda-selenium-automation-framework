package com.agoda.automation.pages;

import com.agoda.automation.base.BasePage;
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

public class HomePage extends BasePage {

    // Locators
    private final By destinationInput = By.id("textInput");
    private final By suggestionsList = By.cssSelector("li[role='option']");
    // Use normalize-space(.) which matches ALL descendant text, not just direct text nodes
    private final By searchButtonXPath = By.xpath("//button[normalize-space(.)='SEARCH']");
    private final By searchButtonContains = By.xpath("//button[contains(@class,'bg-product-primary') and contains(.,'SEARCH')]");
    private final By closePopupButton = By.cssSelector("button[aria-label='Close']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void dismissPopups() {
        try {
            List<WebElement> closeButtons = driver.findElements(closePopupButton);
            for (WebElement btn : closeButtons) {
                if (btn.isDisplayed()) {
                    btn.click();
                    LoggerUtils.info("Dismissed popup");
                }
            }
        } catch (Exception e) {
            LoggerUtils.info("No popups to dismiss");
        }
    }

    public void enterDestination(String destination) {
        WebElement input = WaitUtils.waitForClickability(driver, destinationInput, 20);
        input.click();
        input.clear();
        input.sendKeys(destination);
        LoggerUtils.info("Entered destination: " + destination);
    }

    public void selectFirstSuggestion() {
        List<WebElement> suggestions = WaitUtils.waitForAllVisibility(driver, suggestionsList, 15);
        if (!suggestions.isEmpty()) {
            suggestions.get(0).click();
            LoggerUtils.info("Selected first suggestion from dropdown");
        } else {
            LoggerUtils.error("No suggestions found in dropdown");
            throw new RuntimeException("No suggestions appeared for the entered destination");
        }
    }

    public void handleDatePickerAndSearch() {
        // After selecting a suggestion, Agoda auto-opens the date picker
        // The date picker covers the search area, so we need to either:
        // 1. Select dates and let Agoda transition to guest selector, then find SEARCH
        // 2. Or dismiss the date picker and click SEARCH

        // Strategy: Try to find and click SEARCH directly (sticky header version visible above calendar)
        try {
            WebElement searchBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(searchButtonXPath));
            searchBtn.click();
            LoggerUtils.info("Clicked search button directly (visible above date picker)");
            return;
        } catch (Exception e) {
            LoggerUtils.info("Search button not clickable above date picker, selecting dates first");
        }

        // Try the contains-class version
        try {
            WebElement searchBtn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(searchButtonContains));
            searchBtn.click();
            LoggerUtils.info("Clicked search button (class-contains selector)");
            return;
        } catch (Exception e) {
            LoggerUtils.info("Class-based search button not clickable, pressing Escape and retrying");
        }

        // Press Escape multiple times to close any overlays
        try {
            for (int i = 0; i < 3; i++) {
                driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
                try {
                    WebElement searchBtn = new WebDriverWait(driver, Duration.ofSeconds(3))
                            .until(ExpectedConditions.elementToBeClickable(searchButtonXPath));
                    searchBtn.click();
                    LoggerUtils.info("Clicked search button after Escape (attempt " + (i + 1) + ")");
                    return;
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            LoggerUtils.warn("Escape approach failed: " + e.getMessage());
        }

        // Final: JS click — find any button containing SEARCH text
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                "var buttons = document.querySelectorAll('button');" +
                "for (var i = 0; i < buttons.length; i++) {" +
                "  if (buttons[i].textContent.trim() === 'SEARCH') {" +
                "    buttons[i].click();" +
                "    return true;" +
                "  }" +
                "}" +
                "return false;"
            );
            LoggerUtils.info("Clicked search button via JavaScript text scan");
        } catch (Exception e) {
            LoggerUtils.error("All search button click strategies failed: " + e.getMessage());
            throw new RuntimeException("Could not click search button after all attempts", e);
        }
    }

    public void searchForDestination(String destination) {
        dismissPopups();
        enterDestination(destination);
        selectFirstSuggestion();
        handleDatePickerAndSearch();
    }

    // ==================== NAVIGATION & UI METHODS ====================

    // Navigation tabs at top of homepage
    private final By navigationTabs = By.cssSelector("nav a, header a[href], [class*='HeaderNav'] a");
    private final By hotelsTabLink = By.xpath("//a[contains(.,'Hotels') or contains(.,'hotels') or contains(.,'Stays') or contains(.,'stays')]");
    private final By flightsTabLink = By.xpath("//a[contains(.,'Flight') or contains(.,'flight')]");

    // Guest / Room occupancy selector
    private final By occupancyBox = By.cssSelector("[data-selenium='occupancy-box'], [data-element-name='search-box-occupancy']");
    private final By occupancyBoxXPath = By.xpath("//*[(contains(.,'adult') or contains(.,'Adult') or contains(.,'room') or contains(.,'Room') or contains(.,'guest') or contains(.,'Guest')) and (@role='button' or @tabindex or self::button or contains(@class,'occupancy') or contains(@class,'Occupancy'))]");

    // Currency selector
    private final By currencyButton = By.cssSelector("[data-element-name='currency-selector'], [class*='currency'], button[aria-label*='currency']");
    private final By currencyButtonXPath = By.xpath("//button[contains(@class,'currency') or contains(@aria-label,'currency') or contains(@aria-label,'Currency')]");

    public List<String> getNavigationTabTexts() {
        List<WebElement> tabs = driver.findElements(navigationTabs);
        List<String> tabTexts = new java.util.ArrayList<>();
        for (WebElement tab : tabs) {
            String text = tab.getText().trim();
            if (!text.isEmpty()) {
                tabTexts.add(text);
            }
        }
        LoggerUtils.info("Found " + tabTexts.size() + " navigation tabs: " + tabTexts);
        return tabTexts;
    }

    public boolean isHotelsTabVisible() {
        try {
            WaitUtils.waitForPresence(driver, hotelsTabLink, 10);
            LoggerUtils.info("Hotels tab is visible");
            return true;
        } catch (Exception e) {
            LoggerUtils.warn("Hotels tab not found");
            return false;
        }
    }

    public boolean isFlightsTabVisible() {
        try {
            WaitUtils.waitForPresence(driver, flightsTabLink, 10);
            LoggerUtils.info("Flights tab is visible");
            return true;
        } catch (Exception e) {
            LoggerUtils.warn("Flights tab not found");
            return false;
        }
    }

    public boolean isOccupancySelectorVisible() {
        try {
            WaitUtils.waitForPresence(driver, occupancyBox, 5);
            LoggerUtils.info("Occupancy selector is visible");
            return true;
        } catch (Exception e) {
            try {
                WaitUtils.waitForPresence(driver, occupancyBoxXPath, 5);
                LoggerUtils.info("Occupancy selector is visible (XPath)");
                return true;
            } catch (Exception e2) {
                LoggerUtils.warn("Occupancy selector not found");
                return false;
            }
        }
    }

    public boolean isCurrencySelectorAccessible() {
        try {
            WaitUtils.waitForPresence(driver, currencyButton, 5);
            LoggerUtils.info("Currency selector is accessible");
            return true;
        } catch (Exception e) {
            try {
                WaitUtils.waitForPresence(driver, currencyButtonXPath, 5);
                LoggerUtils.info("Currency selector is accessible (XPath)");
                return true;
            } catch (Exception e2) {
                LoggerUtils.warn("Currency selector not found");
                return false;
            }
        }
    }

    public boolean isSearchFormPresent() {
        try {
            WaitUtils.waitForPresence(driver, destinationInput, 10);
            LoggerUtils.info("Search form is present");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

