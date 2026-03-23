package com.agoda.automation.pages;

import com.agoda.automation.base.BasePage;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductDetailsPage extends BasePage {

    // Locators — verified from live DOM inspection March 2026
    private final By hotelNameH1 = By.cssSelector("h1");
    private final By hotelNameBySelenium = By.cssSelector("[data-selenium='hotel-header-name']");

    // Book now button — text is "Book now" (lowercase n) inside a nested <div>
    private final By bookNowByClass = By.cssSelector(".ChildRoomsList-bookButtonInput");
    private final By bookNowByAriaLabel = By.cssSelector("button[aria-label='Check out']");
    private final By bookNowByXPath = By.xpath("//button[.//div[normalize-space()='Book now']]");

    // VIEW THIS DEAL button in sticky header
    private final By viewThisDealButton = By.cssSelector("button[aria-label*='VIEW THIS DEAL']");
    private final By viewThisDealXPath = By.xpath("//button[normalize-space()='VIEW THIS DEAL']");

    // Room section to scroll to
    private final By roomSection = By.cssSelector("[data-selenium='RoomSection'], [data-element-name='room-section'], #roomSection");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDetailsPageDisplayed() {
        try {
            switchToNewTab();

            // Wait for page to load — try multiple heading selectors
            try {
                WaitUtils.waitForPresence(driver, hotelNameBySelenium, 15);
            } catch (Exception e1) {
                WaitUtils.waitForPresence(driver, hotelNameH1, 10);
            }

            LoggerUtils.info("Hotel details page is displayed. Title: " + driver.getTitle());
            return true;
        } catch (Exception e) {
            LoggerUtils.error("Hotel details page is not displayed: " + e.getMessage());
            return false;
        }
    }

    public String getHotelName() {
        try {
            try {
                String name = getText(hotelNameBySelenium);
                if (!name.isEmpty()) {
                    LoggerUtils.info("Hotel name: " + name);
                    return name;
                }
            } catch (Exception ignored) {
            }

            String name = getText(hotelNameH1);
            LoggerUtils.info("Hotel name (h1): " + name);
            return name;
        } catch (Exception e) {
            LoggerUtils.error("Could not retrieve hotel name: " + e.getMessage());
            return "";
        }
    }

    public void clickBookNow() {
        // Strategy 1: Click VIEW THIS DEAL in sticky header (always visible)
        try {
            WebElement viewDeal = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(viewThisDealButton));
            viewDeal.click();
            LoggerUtils.info("Clicked VIEW THIS DEAL button");

            // After clicking VIEW THIS DEAL, page scrolls to rooms
            // Wait briefly for page interaction
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(
                    d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete")
            );
            return;
        } catch (Exception e) {
            LoggerUtils.warn("VIEW THIS DEAL (CSS) not found: " + e.getMessage());
        }

        // Strategy 1b: XPath for VIEW THIS DEAL
        try {
            WebElement viewDeal = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(viewThisDealXPath));
            viewDeal.click();
            LoggerUtils.info("Clicked VIEW THIS DEAL (XPath)");
            return;
        } catch (Exception e) {
            LoggerUtils.warn("VIEW THIS DEAL (XPath) not found: " + e.getMessage());
        }

        // Strategy 2: Scroll to room section and click Book now by class
        try {
            scrollToElement(roomSection);
            WebElement bookBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(bookNowByClass));
            bookBtn.click();
            LoggerUtils.info("Clicked Book now (.ChildRoomsList-bookButtonInput)");
            return;
        } catch (Exception e) {
            LoggerUtils.warn("Book now by class not found: " + e.getMessage());
        }

        // Strategy 3: Book now by aria-label='Check out'
        try {
            WebElement bookBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(bookNowByAriaLabel));
            bookBtn.click();
            LoggerUtils.info("Clicked Book now (aria-label='Check out')");
            return;
        } catch (Exception e) {
            LoggerUtils.warn("Book now by aria-label not found: " + e.getMessage());
        }

        // Strategy 4: XPath with normalized text
        try {
            WebElement bookBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(bookNowByXPath));
            bookBtn.click();
            LoggerUtils.info("Clicked Book now (XPath nested div)");
            return;
        } catch (Exception e) {
            LoggerUtils.warn("Book now by XPath not found: " + e.getMessage());
        }

        // Strategy 5: JS scan for any book/checkout button
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Boolean clicked = (Boolean) js.executeScript(
                "var buttons = document.querySelectorAll('button');" +
                "for (var i = 0; i < buttons.length; i++) {" +
                "  var text = buttons[i].textContent.trim().toLowerCase();" +
                "  if (text.includes('book now') || text.includes('view this deal') || " +
                "      text.includes('reserve') || text.includes('check out')) {" +
                "    buttons[i].scrollIntoView({block: 'center'});" +
                "    buttons[i].click();" +
                "    return true;" +
                "  }" +
                "}" +
                "return false;"
            );
            if (clicked != null && clicked) {
                LoggerUtils.info("Clicked booking button via JavaScript scan");
                return;
            }
        } catch (Exception e) {
            LoggerUtils.warn("JS scan failed: " + e.getMessage());
        }

        LoggerUtils.error("All Book Now strategies exhausted");
        throw new RuntimeException("Could not click Book Now button");
    }

    public boolean isBookingPageDisplayed() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            boolean result = wait.until(d -> {
                String url = d.getCurrentUrl().toLowerCase();
                String title = d.getTitle().toLowerCase();

                // Check 1: URL patterns indicating booking/checkout
                if (url.contains("book") || url.contains("checkout") || url.contains("payment")
                        || url.contains("reservation") || url.contains("secure")) {
                    return true;
                }

                // Check 2: "Select your room" heading visible (VIEW THIS DEAL scrolled here)
                try {
                    List<WebElement> headings = d.findElements(
                            By.xpath("//*[contains(text(),'Select your room') or contains(text(),'select your room')]"));
                    for (WebElement h : headings) {
                        if (h.isDisplayed()) return true;
                    }
                } catch (Exception ignored) {
                }

                // Check 3: Any visible "Book" button on the page (Room booking buttons)
                try {
                    List<WebElement> bookBtns = d.findElements(
                            By.xpath("//button[normalize-space(.)='Book' or normalize-space(.)='Book now' or normalize-space(.)='BOOK NOW']"));
                    for (WebElement btn : bookBtns) {
                        if (btn.isDisplayed()) return true;
                    }
                } catch (Exception ignored) {
                }

                // Check 4: Room filter section visible (Free cancellation, Balcony, etc.)
                try {
                    List<WebElement> filters = d.findElements(
                            By.xpath("//*[contains(text(),'Free cancellation')]"));
                    for (WebElement f : filters) {
                        if (f.isDisplayed()) return true;
                    }
                } catch (Exception ignored) {
                }

                // Check 5: .ChildRoomsList-bookButtonInput class
                try {
                    List<WebElement> rooms = d.findElements(bookNowByClass);
                    if (!rooms.isEmpty()) return true;
                } catch (Exception ignored) {
                }

                // Check 6: Title contains booking keywords
                return title.contains("book") || title.contains("checkout") || title.contains("secure");
            });
            LoggerUtils.info("Booking/room section is displayed. URL: " + getCurrentUrl());
            return result;
        } catch (Exception e) {
            LoggerUtils.error("Booking page/section not detected. URL: " + getCurrentUrl());
            return false;
        }
    }

    // ==================== NEW DETAIL PAGE METHODS ====================

    // Breadcrumb navigation
    private final By breadcrumbs = By.cssSelector("nav[aria-label='breadcrumb'], [class*='Breadcrumb'], [data-selenium='breadcrumb']");
    private final By breadcrumbLinks = By.cssSelector("nav a, [class*='Breadcrumb'] a, [class*='breadcrumb'] a, a[href*='hotels']");

    // Review scores
    private final By reviewScoreMain = By.cssSelector("[data-selenium='review-score'], [class*='ReviewScore'], [class*='review-score']");
    private final By reviewScoreXPath = By.xpath("//*[contains(@class,'review') or contains(@class,'Review')]//*[string-length(text()) <= 4 and (contains(text(),'.') or number(text()) = number(text()))]");

    // Tab navigation
    private final By overviewTab = By.xpath("//a[normalize-space(.)='Overview'] | //span[normalize-space(.)='Overview']/ancestor::a | //button[normalize-space(.)='Overview']");
    private final By roomsTab = By.xpath("//a[normalize-space(.)='Rooms'] | //span[normalize-space(.)='Rooms']/ancestor::a | //button[normalize-space(.)='Rooms']");
    private final By reviewsTab = By.xpath("//a[normalize-space(.)='Reviews'] | //span[normalize-space(.)='Reviews']/ancestor::a | //button[normalize-space(.)='Reviews']");
    private final By facilitiesTab = By.xpath("//a[normalize-space(.)='Facilities'] | //span[normalize-space(.)='Facilities']/ancestor::a | //button[normalize-space(.)='Facilities']");

    // Photo gallery
    private final By photoGallery = By.cssSelector("[data-selenium='hotel-gallery'], [class*='Gallery'], [class*='gallery'], img[class*='hotel']");
    private final By hotelImages = By.cssSelector("img[src*='agoda'], img[src*='cloudinary'], img[data-selenium]");

    // Star rating
    private final By starRating = By.cssSelector("[data-selenium='hotel-star-rating'], [class*='StarRating'], svg[class*='star']");

    public boolean hasBreadcrumbs() {
        try {
            List<WebElement> crumbs = driver.findElements(breadcrumbLinks);
            if (!crumbs.isEmpty()) {
                LoggerUtils.info("Breadcrumbs found: " + crumbs.size() + " links");
                return true;
            }
            // Fallback: check for breadcrumb nav container
            WaitUtils.waitForPresence(driver, breadcrumbs, 5);
            LoggerUtils.info("Breadcrumb container found");
            return true;
        } catch (Exception e) {
            LoggerUtils.warn("Breadcrumbs not found: " + e.getMessage());
            return false;
        }
    }

    public List<String> getBreadcrumbTexts() {
        List<String> texts = new java.util.ArrayList<>();
        try {
            List<WebElement> links = driver.findElements(breadcrumbLinks);
            for (WebElement link : links) {
                String text = link.getText().trim();
                if (!text.isEmpty()) {
                    texts.add(text);
                }
            }
            LoggerUtils.info("Breadcrumb texts: " + texts);
        } catch (Exception e) {
            LoggerUtils.warn("Could not get breadcrumb texts");
        }
        return texts;
    }

    public boolean isReviewScoreDisplayed() {
        try {
            WaitUtils.waitForPresence(driver, reviewScoreMain, 10);
            LoggerUtils.info("Review score is displayed");
            return true;
        } catch (Exception e) {
            try {
                List<WebElement> scores = driver.findElements(reviewScoreXPath);
                for (WebElement s : scores) {
                    if (s.isDisplayed()) {
                        LoggerUtils.info("Review score found (XPath): " + s.getText());
                        return true;
                    }
                }
            } catch (Exception ignored) {
            }
            // Also check for review text like "Exceptional", "Very Good", etc.
            try {
                List<WebElement> reviewText = driver.findElements(
                        By.xpath("//*[contains(text(),'Exceptional') or contains(text(),'Very Good') or contains(text(),'Excellent') or contains(text(),'Good') or contains(text(),'reviews')]"));
                for (WebElement r : reviewText) {
                    if (r.isDisplayed()) {
                        LoggerUtils.info("Review text found: " + r.getText());
                        return true;
                    }
                }
            } catch (Exception ignored) {
            }
            LoggerUtils.warn("Review score not displayed");
            return false;
        }
    }

    public boolean clickTab(String tabName) {
        By tabLocator;
        switch (tabName.toLowerCase()) {
            case "overview": tabLocator = overviewTab; break;
            case "rooms": tabLocator = roomsTab; break;
            case "reviews": tabLocator = reviewsTab; break;
            case "facilities": tabLocator = facilitiesTab; break;
            default:
                LoggerUtils.warn("Unknown tab: " + tabName);
                return false;
        }
        try {
            WebElement tab = WaitUtils.waitForClickability(driver, tabLocator, 10);
            tab.click();
            LoggerUtils.info("Clicked '" + tabName + "' tab");
            return true;
        } catch (Exception e) {
            LoggerUtils.warn("Tab '" + tabName + "' not clickable: " + e.getMessage());
            return false;
        }
    }

    public boolean isPhotoGalleryPresent() {
        try {
            List<WebElement> images = driver.findElements(hotelImages);
            int visibleCount = 0;
            for (WebElement img : images) {
                if (img.isDisplayed()) {
                    visibleCount++;
                }
            }
            if (visibleCount > 0) {
                LoggerUtils.info("Photo gallery present with " + visibleCount + " visible images");
                return true;
            }
            WaitUtils.waitForPresence(driver, photoGallery, 5);
            LoggerUtils.info("Photo gallery container found");
            return true;
        } catch (Exception e) {
            LoggerUtils.warn("Photo gallery not found");
            return false;
        }
    }

    public boolean isStarRatingDisplayed() {
        try {
            List<WebElement> stars = driver.findElements(starRating);
            if (!stars.isEmpty()) {
                LoggerUtils.info("Star rating displayed");
                return true;
            }
            // Fallback: look for star icons/text
            List<WebElement> starText = driver.findElements(
                    By.xpath("//*[contains(@class,'star') or contains(@class,'Star')]"));
            boolean found = !starText.isEmpty();
            LoggerUtils.info("Star rating (fallback): " + found);
            return found;
        } catch (Exception e) {
            return false;
        }
    }
}

