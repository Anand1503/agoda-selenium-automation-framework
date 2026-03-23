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

/**
 * Tests for hotel property details page features:
 * hotel info, reviews, photos, tabs, and breadcrumbs.
 */
public class PropertyDetailsTest extends BaseTest {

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

    private void navigateToPropertyDetails() {
        homePage.searchForDestination(destination);
        WaitUtils.waitForPageLoadComplete(driver);
        Assert.assertTrue(searchResultsPage.isResultsDisplayed(), "Search results should display");
        searchResultsPage.clickFirstHotel();
        Assert.assertTrue(productDetailsPage.isDetailsPageDisplayed(), "Details page should display");
        WaitUtils.waitForPageLoadComplete(driver);
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "Verify hotel name is displayed on details page")
    public void testHotelNameDisplayed() {
        LoggerUtils.info("Test: Verify hotel name on details page");

        navigateToPropertyDetails();

        String hotelName = productDetailsPage.getHotelName();
        Assert.assertFalse(hotelName.isEmpty(), "Hotel name should be displayed on details page");
        Assert.assertTrue(hotelName.length() >= 3, "Hotel name should be meaningful: " + hotelName);

        LoggerUtils.info("Hotel name displayed: " + hotelName);
    }

    @Test(priority = 2, groups = {"regression"},
            description = "Verify photo gallery is present on details page")
    public void testPhotoGalleryPresent() {
        LoggerUtils.info("Test: Verify photo gallery on details page");

        navigateToPropertyDetails();

        boolean galleryPresent = productDetailsPage.isPhotoGalleryPresent();
        Assert.assertTrue(galleryPresent, "Photo gallery should be present on hotel details page");

        LoggerUtils.info("Photo gallery is present");
    }

    @Test(priority = 3, groups = {"regression"},
            description = "Verify review scores are displayed")
    public void testReviewScoresDisplayed() {
        LoggerUtils.info("Test: Verify review scores on details page");

        navigateToPropertyDetails();

        boolean scoresDisplayed = productDetailsPage.isReviewScoreDisplayed();
        Assert.assertTrue(scoresDisplayed, "Review scores should be displayed on hotel details page");

        LoggerUtils.info("Review scores are displayed");
    }

    @Test(priority = 4, groups = {"regression"},
            description = "Verify page title contains hotel/Agoda reference")
    public void testPageTitleValid() {
        LoggerUtils.info("Test: Verify page title on details page");

        navigateToPropertyDetails();

        String title = driver.getTitle().toLowerCase();
        Assert.assertFalse(title.isEmpty(), "Page title should not be empty");
        boolean valid = title.contains("hotel") || title.contains("agoda")
                || title.contains("price") || title.contains("review") || title.contains("best");
        Assert.assertTrue(valid, "Page title should contain hotel/booking keywords: " + title);
        Assert.assertTrue(title.length() >= 10, "Title should be descriptive (>=10 chars): " + title);

        LoggerUtils.info("Page title is valid: " + title);
    }

    @Test(priority = 5, groups = {"smoke", "regression"},
            description = "Verify details page URL contains hotel identifier")
    public void testDetailsPageUrl() {
        LoggerUtils.info("Test: Verify details page URL");

        navigateToPropertyDetails();

        String url = driver.getCurrentUrl().toLowerCase();
        boolean valid = url.contains("hotel") || url.contains("property") || url.contains("agoda");
        Assert.assertTrue(valid, "Details page URL should contain hotel/property: " + url);
        Assert.assertTrue(url.startsWith("https://"), "URL should use HTTPS: " + url);

        LoggerUtils.info("Details page URL is valid: " + url);
    }
}
