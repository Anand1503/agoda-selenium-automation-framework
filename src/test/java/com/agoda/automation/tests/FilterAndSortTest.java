package com.agoda.automation.tests;

import com.agoda.automation.base.BaseTest;
import com.agoda.automation.config.ConfigReader;
import com.agoda.automation.pages.HomePage;
import com.agoda.automation.pages.SearchResultsPage;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Tests for search results page features:
 * filters, sorting, result counts, and UI elements.
 */
public class FilterAndSortTest extends BaseTest {

    private HomePage homePage;
    private SearchResultsPage searchResultsPage;
    private String destination;

    @BeforeMethod(alwaysRun = true)
    public void initPages() {
        homePage = new HomePage(driver);
        searchResultsPage = new SearchResultsPage(driver);
        destination = ConfigReader.getProperty("search.destination", "Goa");
    }

    private void navigateToSearchResults() {
        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);
        Assert.assertTrue(searchResultsPage.isResultsDisplayed(),
                "Search results should be displayed before testing filters/sort");
    }

    @Test(priority = 1, groups = {"regression"},
            description = "Verify filter sidebar is present on search results page")
    public void testFilterSidebarPresent() {
        LoggerUtils.info("Test: Verify filter sidebar on search results page");

        navigateToSearchResults();

        boolean present = searchResultsPage.isFilterSidebarPresent();
        Assert.assertTrue(present, "Filter sidebar should be present on search results page");

        LoggerUtils.info("Filter sidebar is present");
    }

    @Test(priority = 2, groups = {"regression"},
            description = "Verify sort bar is present on search results page")
    public void testSortBarPresent() {
        LoggerUtils.info("Test: Verify sort bar on search results page");

        navigateToSearchResults();

        boolean present = searchResultsPage.isSortBarPresent();
        Assert.assertTrue(present, "Sort bar should be present on search results page");

        LoggerUtils.info("Sort bar is present");
    }

    @Test(priority = 3, groups = {"smoke", "regression"},
            description = "Verify search results contain multiple property cards")
    public void testMultipleResultsDisplayed() {
        LoggerUtils.info("Test: Verify multiple property cards on results page");

        navigateToSearchResults();

        int count = searchResultsPage.getSearchResultCount();
        Assert.assertTrue(count > 1, "Should have more than 1 property card (found " + count + ")");
        Assert.assertTrue(count <= 100, "Result count should be reasonable (<=100), got: " + count);

        LoggerUtils.info("Found " + count + " property cards");
    }

    @Test(priority = 4, groups = {"smoke", "regression"},
            description = "Verify first hotel name is not empty")
    public void testFirstHotelNameNotEmpty() {
        LoggerUtils.info("Test: Verify first hotel has a valid name");

        navigateToSearchResults();

        String name = searchResultsPage.getFirstHotelName();
        Assert.assertFalse(name.isEmpty(), "First hotel name should not be empty");
        Assert.assertTrue(name.length() >= 3, "Hotel name should be at least 3 chars: " + name);

        LoggerUtils.info("First hotel name: " + name);
    }

    @Test(priority = 5, groups = {"regression"},
            description = "Verify search URL contains destination keyword")
    public void testSearchUrlContainsDestination() {
        LoggerUtils.info("Test: Verify search URL contains destination");

        navigateToSearchResults();

        String currentUrl = driver.getCurrentUrl().toLowerCase();
        boolean containsSearch = currentUrl.contains("search") || currentUrl.contains("goa");
        Assert.assertTrue(containsSearch,
                "URL should contain 'search' or destination: " + currentUrl);
        Assert.assertTrue(currentUrl.startsWith("https://"), "URL should use HTTPS: " + currentUrl);

        LoggerUtils.info("URL correctly reflects search: " + currentUrl);
    }
}
