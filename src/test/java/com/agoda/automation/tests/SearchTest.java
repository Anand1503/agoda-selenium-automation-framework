package com.agoda.automation.tests;

import com.agoda.automation.base.BaseTest;
import com.agoda.automation.config.ConfigReader;
import com.agoda.automation.pages.HomePage;
import com.agoda.automation.pages.ProductDetailsPage;
import com.agoda.automation.pages.SearchResultsPage;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SearchTest extends BaseTest {

    private HomePage homePage;
    private SearchResultsPage searchResultsPage;
    private ProductDetailsPage productDetailsPage;
    private String destination;

    @BeforeMethod(alwaysRun = true)
    public void initPages() {
        homePage = new HomePage(driver);
        searchResultsPage = new SearchResultsPage(driver);
        productDetailsPage = new ProductDetailsPage(driver);
        destination = ConfigReader.getProperty("search.destination", "Goa");
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "Search for a hotel/destination on Agoda")
    public void testSearchForHotel() {
        LoggerUtils.info("Test: Searching for destination - " + destination);

        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);

        boolean resultsDisplayed = searchResultsPage.isResultsDisplayed();
        Assert.assertTrue(resultsDisplayed, "Search results should be displayed after search");

        LoggerUtils.info("Search completed successfully for: " + destination);
    }

    @Test(priority = 2, groups = {"regression"},
            description = "Validate search results are displayed correctly")
    public void testValidateSearchResults() {
        LoggerUtils.info("Test: Validating search results for - " + destination);

        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);

        int resultCount = searchResultsPage.getSearchResultCount();
        Assert.assertTrue(resultCount > 0, "At least one search result should be displayed");
        Assert.assertTrue(resultCount <= 100, "Result count should be reasonable (<=100), got: " + resultCount);
        LoggerUtils.info("Search result count: " + resultCount);

        String firstHotelName = searchResultsPage.getFirstHotelName();
        Assert.assertFalse(firstHotelName.isEmpty(), "First hotel name should not be empty");
        Assert.assertTrue(firstHotelName.length() >= 3, "Hotel name should have at least 3 characters: " + firstHotelName);
        LoggerUtils.info("First hotel: " + firstHotelName);
    }

    @Test(priority = 3, groups = {"smoke", "regression"},
            description = "Open hotel details page from search results")
    public void testOpenDetailsPage() {
        LoggerUtils.info("Test: Opening hotel details page for - " + destination);

        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);

        Assert.assertTrue(searchResultsPage.isResultsDisplayed(), "Search results should be displayed");

        searchResultsPage.clickFirstHotel();

        boolean detailsDisplayed = productDetailsPage.isDetailsPageDisplayed();
        Assert.assertTrue(detailsDisplayed, "Hotel details page should be displayed");

        String hotelName = productDetailsPage.getHotelName();
        Assert.assertFalse(hotelName.isEmpty(), "Hotel name on details page should not be empty");
        Assert.assertTrue(hotelName.length() >= 3, "Hotel name should be meaningful: " + hotelName);
        LoggerUtils.info("Opened details for hotel: " + hotelName);
    }

    @Test(priority = 4, groups = {"regression"},
            description = "Add product to cart by clicking Book Now")
    public void testAddToCart() {
        LoggerUtils.info("Test: Add to cart flow for - " + destination);

        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);

        Assert.assertTrue(searchResultsPage.isResultsDisplayed(), "Search results should be displayed");

        searchResultsPage.clickFirstHotel();

        Assert.assertTrue(productDetailsPage.isDetailsPageDisplayed(), "Hotel details page should be displayed");

        productDetailsPage.clickBookNow();

        boolean bookingPageDisplayed = productDetailsPage.isBookingPageDisplayed();
        Assert.assertTrue(bookingPageDisplayed, "Booking/checkout page should be displayed after clicking Book Now");
        LoggerUtils.info("Successfully navigated to booking page");
    }
}
