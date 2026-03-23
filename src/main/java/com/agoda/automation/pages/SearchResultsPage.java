package com.agoda.automation.pages;

import com.agoda.automation.base.BasePage;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class SearchResultsPage extends BasePage {

    // Locators — multiple strategies for resilience
    private final By hotelCardsByAria = By.cssSelector("div[aria-label='Property Card']");
    private final By hotelCardsBySelenium = By.cssSelector("[data-selenium='hotel-item']");
    private final By hotelNameLinks = By.cssSelector("div[aria-label='Property Card'] a[href*='/hotel/']");
    private final By hotelNameSpans = By.cssSelector("div[aria-label='Property Card'] h3, div[aria-label='Property Card'] a span");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isResultsDisplayed() {
        try {
            // Wait for URL to indicate search results page
            WaitUtils.waitForUrlContains(driver, "search", 20);

            // Try aria-based card first, then data-selenium
            try {
                WaitUtils.waitForPresence(driver, hotelCardsByAria, 20);
                LoggerUtils.info("Search results displayed (aria-based cards)");
                return true;
            } catch (Exception e1) {
                WaitUtils.waitForPresence(driver, hotelCardsBySelenium, 10);
                LoggerUtils.info("Search results displayed (data-selenium cards)");
                return true;
            }
        } catch (Exception e) {
            LoggerUtils.error("Search results are not displayed: " + e.getMessage());
            return false;
        }
    }

    public int getSearchResultCount() {
        try {
            List<WebElement> results;
            try {
                results = WaitUtils.waitForAllVisibility(driver, hotelCardsByAria, 20);
            } catch (Exception e1) {
                results = WaitUtils.waitForAllVisibility(driver, hotelCardsBySelenium, 10);
            }
            int count = results.size();
            LoggerUtils.info("Found " + count + " search results");
            return count;
        } catch (Exception e) {
            LoggerUtils.error("Could not get search result count: " + e.getMessage());
            return 0;
        }
    }

    public String getFirstHotelName() {
        try {
            List<WebElement> names = WaitUtils.waitForAllVisibility(driver, hotelNameSpans, 20);
            if (!names.isEmpty()) {
                for (WebElement name : names) {
                    String text = name.getText().trim();
                    if (!text.isEmpty()) {
                        LoggerUtils.info("First hotel name: " + text);
                        return text;
                    }
                }
            }
        } catch (Exception e) {
            LoggerUtils.error("Could not get hotel name: " + e.getMessage());
        }
        return "";
    }

    public void clickFirstHotel() {
        // Strategy 1: Click hotel link with href containing /hotel/
        try {
            WebElement hotelLink = WaitUtils.waitForClickability(driver, hotelNameLinks, 15);
            hotelLink.click();
            LoggerUtils.info("Clicked first hotel link (href-based)");
            return;
        } catch (Exception e) {
            LoggerUtils.warn("href-based click failed: " + e.getMessage());
        }

        // Strategy 2: Click the first property card anchor
        try {
            List<WebElement> cards = driver.findElements(By.cssSelector("div[aria-label='Property Card'] a"));
            for (WebElement card : cards) {
                String href = card.getAttribute("href");
                if (href != null && (href.contains("/hotel/") || href.contains("property"))) {
                    card.click();
                    LoggerUtils.info("Clicked first hotel (card anchor)");
                    return;
                }
            }
        } catch (Exception e) {
            LoggerUtils.warn("Card anchor click failed: " + e.getMessage());
        }

        // Strategy 3: JS click on first property card link
        try {
            clickWithJS(By.cssSelector("div[aria-label='Property Card'] a"));
            LoggerUtils.info("Clicked first hotel via JS");
        } catch (Exception e) {
            LoggerUtils.error("All click strategies failed for first hotel: " + e.getMessage());
            throw new RuntimeException("Could not click on first hotel result", e);
        }
    }

    // ==================== FILTER & SORT METHODS ====================

    // Sort dropdown
    private final By sortDropdown = By.cssSelector("[data-selenium='sort-bar'], [data-element-name='search-sort-bar']");
    private final By sortByPriceOption = By.xpath("//*[contains(text(),'Price') and (contains(text(),'lowest') or contains(text(),'low'))]");
    private final By sortByReviewOption = By.xpath("//*[contains(text(),'review') or contains(text(),'Review')]");

    // Filters
    private final By freeCancellationFilter = By.xpath("//span[contains(text(),'Free cancellation')]/ancestor::label | //span[contains(text(),'Free cancellation')]/ancestor::button");
    private final By fiveStarFilter = By.xpath("//span[contains(text(),'5')]/ancestor::label[contains(@class,'star') or contains(@data-element-name,'star')] | //*[@data-element-name='search-filter-starating']//span[text()='5']/ancestor::label");

    // Result count text
    private final By resultCountText = By.cssSelector("[data-selenium='search-result-count'], [class*='ResultCount']");
    private final By resultCountXPath = By.xpath("//*[contains(text(),'properties') or contains(text(),'Properties') or contains(text(),'results')]");

    // Price elements on cards
    private final By cardPrices = By.cssSelector("div[aria-label='Property Card'] [data-selenium='display-price'], div[aria-label='Property Card'] span[class*='Price']");

    public void clickSortDropdown() {
        try {
            WebElement sort = WaitUtils.waitForClickability(driver, sortDropdown, 10);
            sort.click();
            LoggerUtils.info("Opened sort dropdown");
        } catch (Exception e) {
            // Try clicking on "Best match" or similar text
            try {
                WebElement bestMatch = driver.findElement(By.xpath("//*[contains(text(),'Best match') or contains(text(),'Recommended')]"));
                bestMatch.click();
                LoggerUtils.info("Opened sort via 'Best match' text click");
            } catch (Exception e2) {
                LoggerUtils.warn("Could not open sort dropdown: " + e.getMessage());
            }
        }
    }

    public void sortByPrice() {
        clickSortDropdown();
        try {
            WebElement priceOption = WaitUtils.waitForClickability(driver, sortByPriceOption, 5);
            priceOption.click();
            LoggerUtils.info("Selected sort by price (lowest first)");
            // Wait for results to re-render
            WaitUtils.waitForUrlContains(driver, "sort", 10);
        } catch (Exception e) {
            LoggerUtils.warn("Sort by price option not found: " + e.getMessage());
        }
    }

    public void applyFreeCancellationFilter() {
        try {
            WebElement filter = WaitUtils.waitForClickability(driver, freeCancellationFilter, 10);
            filter.click();
            LoggerUtils.info("Applied Free Cancellation filter");
            // Wait for filter to be applied
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            LoggerUtils.warn("Free cancellation filter not found: " + e.getMessage());
        }
    }

    public String getResultCountDisplayText() {
        try {
            String text = getText(resultCountText);
            LoggerUtils.info("Result count text: " + text);
            return text;
        } catch (Exception e1) {
            try {
                List<WebElement> elems = driver.findElements(resultCountXPath);
                for (WebElement elem : elems) {
                    String text = elem.getText().trim();
                    if (text.contains("propert") || text.contains("result")) {
                        LoggerUtils.info("Result count text (XPath): " + text);
                        return text;
                    }
                }
            } catch (Exception e2) {
                LoggerUtils.warn("Result count text not found");
            }
        }
        return "";
    }

    public boolean isFilterSidebarPresent() {
        try {
            // Check for any filter-related elements on the page
            List<WebElement> filters = driver.findElements(
                    By.xpath("//*[contains(text(),'Free cancellation') or contains(text(),'Star rating') or contains(text(),'Property type') or contains(text(),'Price')]"));
            boolean present = !filters.isEmpty();
            LoggerUtils.info("Filter sidebar present: " + present);
            return present;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSortBarPresent() {
        try {
            List<WebElement> sortElements = driver.findElements(
                    By.xpath("//*[contains(text(),'Best match') or contains(text(),'Recommended') or contains(text(),'Sort')]"));
            boolean present = !sortElements.isEmpty();
            LoggerUtils.info("Sort bar present: " + present);
            return present;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isUrlUpdatedWithFilter() {
        String url = getCurrentUrl().toLowerCase();
        boolean updated = url.contains("filter") || url.contains("free") || url.contains("cancel");
        LoggerUtils.info("URL contains filter params: " + updated + " — " + url);
        return updated;
    }
}

