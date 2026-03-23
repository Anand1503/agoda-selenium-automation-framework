package com.agoda.automation.components;

import com.agoda.automation.utils.LoggerUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Reusable component representing a single property/hotel card
 * on the search results page.
 * Wraps a WebElement and provides clean accessors.
 */
public class PropertyCardComponent {

    private final WebElement cardElement;

    // Relative locators (within the card element)
    private static final By NAME_LOCATOR = By.cssSelector("h3, a span");
    private static final By LINK_LOCATOR = By.cssSelector("a[href*='/hotel/'], a[href*='property']");
    private static final By PRICE_LOCATOR = By.cssSelector("[data-element-name='property-card-price'], span[data-selenium='display-price']");

    public PropertyCardComponent(WebElement cardElement) {
        this.cardElement = cardElement;
    }

    public String getName() {
        try {
            WebElement nameEl = cardElement.findElement(NAME_LOCATOR);
            String name = nameEl.getText().trim();
            LoggerUtils.debug("[PropertyCard] Name: " + name);
            return name;
        } catch (Exception e) {
            LoggerUtils.warn("[PropertyCard] Could not get name: " + e.getMessage());
            return "";
        }
    }

    public String getPrice() {
        try {
            WebElement priceEl = cardElement.findElement(PRICE_LOCATOR);
            String price = priceEl.getText().trim();
            LoggerUtils.debug("[PropertyCard] Price: " + price);
            return price;
        } catch (Exception e) {
            LoggerUtils.warn("[PropertyCard] Could not get price: " + e.getMessage());
            return "";
        }
    }

    public String getLink() {
        try {
            WebElement linkEl = cardElement.findElement(LINK_LOCATOR);
            return linkEl.getAttribute("href");
        } catch (Exception e) {
            LoggerUtils.warn("[PropertyCard] Could not get link: " + e.getMessage());
            return "";
        }
    }

    public void click() {
        try {
            WebElement linkEl = cardElement.findElement(LINK_LOCATOR);
            linkEl.click();
            LoggerUtils.info("[PropertyCard] Clicked property card");
        } catch (Exception e) {
            // Fallback: click the card itself
            cardElement.click();
            LoggerUtils.info("[PropertyCard] Clicked card element directly");
        }
    }

    public boolean isDisplayed() {
        return cardElement.isDisplayed();
    }
}
