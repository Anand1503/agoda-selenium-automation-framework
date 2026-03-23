package com.agoda.automation.tests;

import com.agoda.automation.base.BaseTest;
import com.agoda.automation.config.ConfigReader;
import com.agoda.automation.pages.HomePage;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Tests for homepage navigation elements, search form components,
 * and header UI features.
 */
public class NavigationTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(alwaysRun = true)
    public void initPages() {
        homePage = new HomePage(driver);
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "Verify search form is present on homepage")
    public void testSearchFormPresent() {
        LoggerUtils.info("Test: Verify search form is present on homepage");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        boolean formPresent = homePage.isSearchFormPresent();
        Assert.assertTrue(formPresent, "Search form should be visible on homepage");

        LoggerUtils.info("Search form is present on homepage");
    }

    @Test(priority = 2, groups = {"regression"},
            description = "Verify navigation tabs are visible on homepage")
    public void testNavigationTabsVisible() {
        LoggerUtils.info("Test: Verify main navigation tabs on homepage");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        List<String> tabs = homePage.getNavigationTabTexts();
        Assert.assertFalse(tabs.isEmpty(), "Navigation tabs should be present");
        Assert.assertTrue(tabs.size() >= 2, "Should have at least 2 nav tabs, found: " + tabs.size());

        LoggerUtils.info("Navigation tabs found (" + tabs.size() + "): " + tabs);
    }

    @Test(priority = 3, groups = {"smoke", "regression"},
            description = "Verify Hotels tab is visible")
    public void testHotelsTabVisible() {
        LoggerUtils.info("Test: Verify Hotels tab is visible");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        boolean visible = homePage.isHotelsTabVisible();
        Assert.assertTrue(visible, "Hotels tab should be visible on homepage");

        LoggerUtils.info("Hotels tab is visible");
    }

    @Test(priority = 4, groups = {"regression"},
            description = "Verify Flights tab is visible")
    public void testFlightsTabVisible() {
        LoggerUtils.info("Test: Verify Flights tab is visible");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        boolean visible = homePage.isFlightsTabVisible();
        Assert.assertTrue(visible, "Flights tab should be visible on homepage");

        LoggerUtils.info("Flights tab is visible");
    }

    @Test(priority = 5, groups = {"regression"},
            description = "Verify occupancy selector is present")
    public void testOccupancySelectorPresent() {
        LoggerUtils.info("Test: Verify guest/room occupancy selector is present");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        boolean visible = homePage.isOccupancySelectorVisible();
        Assert.assertTrue(visible, "Occupancy selector should be visible on search form");

        LoggerUtils.info("Occupancy selector is present");
    }

    @Test(priority = 6, groups = {"smoke", "regression"},
            description = "Verify entering a destination shows suggestions")
    public void testDestinationSuggestions() {
        LoggerUtils.info("Test: Verify destination auto-suggestions");

        homePage.dismissPopups();
        WaitUtils.waitForPageLoadComplete(driver);

        String destination = ConfigReader.getProperty("search.destination", "Goa");
        homePage.enterDestination(destination);

        try {
            homePage.selectFirstSuggestion();
            LoggerUtils.info("Suggestions appeared and first was selectable for: " + destination);
        } catch (Exception e) {
            Assert.fail("Suggestions should appear for destination: " + destination);
        }
    }
}
