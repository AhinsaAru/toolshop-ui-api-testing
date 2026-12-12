package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.pages.components.HeaderComponent;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Represents a single product's details page (/product/{id}). */
public class ProductDetailsPage extends BasePage {
    private static final By PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private static final By UNIT_PRICE = By.cssSelector("[data-test='unit-price']");
    private static final By DESCRIPTION = By.cssSelector("[data-test='product-description']");
    private static final By CO2_RATING = By.cssSelector("[data-test='co2-rating-badge']");
    private static final By SPECS_TITLE = By.cssSelector("[data-test='specs-title']");
    private static final By SPEC_ROWS = By.cssSelector("[data-test='spec-row']");
    private static final By SPEC_NAME = By.cssSelector("[data-test='spec-name']");
    private static final By SPEC_VALUE = By.cssSelector("[data-test='spec-value']");
    // The category and brand badges have no data-test attribute; aria-label is the most stable hook available.
    private static final By CATEGORY_BADGE = By.cssSelector("[aria-label='category']");
    private static final By BRAND_BADGE = By.cssSelector("[aria-label='brand']");
    private static final By QUANTITY = By.cssSelector("[data-test='quantity']");
    private static final By INCREASE_QUANTITY = By.cssSelector("[data-test='increase-quantity']");
    private static final By DECREASE_QUANTITY = By.cssSelector("[data-test='decrease-quantity']");
    private static final By ADD_TO_CART = By.cssSelector("[data-test='add-to-cart']");

    private String lastNotification;

    public ProductDetailsPage open(String productUrl) {
        driver.get(productUrl);
        return waitUntilLoaded();
    }

    /** Used after navigating here by clicking a product card. */
    ProductDetailsPage waitUntilLoaded() {
        waitForPageReady(PRODUCT_NAME);
        return this;
    }

    public String getProductName() {
        return getText(PRODUCT_NAME);
    }

    /** The page shows the price without a currency sign, e.g. "12.01". */
    public BigDecimal getUnitPrice() {
        return new BigDecimal(getText(UNIT_PRICE).replaceAll("[^0-9.]", "")).setScale(2);
    }

    public String getCategory() {
        return getText(CATEGORY_BADGE);
    }

    public String getBrand() {
        return getText(BRAND_BADGE);
    }

    public String getDescription() {
        return getText(DESCRIPTION);
    }

    public boolean isCo2RatingDisplayed() {
        return waitForVisible(CO2_RATING).isDisplayed();
    }

    public String getSpecificationsTitle() {
        return getText(SPECS_TITLE);
    }

    /** Specification table as name -> value, in page order, e.g. "Weight" -> "280g". */
    public Map<String, String> getSpecifications() {
        waitForVisible(SPEC_ROWS);
        Map<String, String> specs = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(SPEC_ROWS)) {
            specs.put(row.findElement(SPEC_NAME).getText().trim(), row.findElement(SPEC_VALUE).getText().trim());
        }
        return specs;
    }

    public int getQuantity() {
        return Integer.parseInt(waitForVisible(QUANTITY).getAttribute("value"));
    }

    public ProductDetailsPage increaseQuantity() {
        click(INCREASE_QUANTITY);
        return this;
    }

    public ProductDetailsPage decreaseQuantity() {
        click(DECREASE_QUANTITY);
        return this;
    }

    /** Types a quantity and leaves the field, so the page applies its own limits (1-99). */
    public ProductDetailsPage typeQuantity(String quantity) {
        replaceValueAndLeaveField(QUANTITY, quantity);
        return this;
    }

    /** Types a value the page will reject, and keeps the warning it shows (e.g. "You can order at most 99..."). */
    public ProductDetailsPage typeQuantityExpectingWarning(String quantity) {
        lastNotification = performAndGetNewToast(() -> replaceValueAndLeaveField(QUANTITY, quantity));
        return this;
    }

    public ProductDetailsPage addToCart() {
        lastNotification = performAndGetNewToast(() -> click(ADD_TO_CART));
        return this;
    }

    /** The notification shown by the last addToCart() or typeQuantityExpectingWarning(). */
    public String getLastNotification() {
        return lastNotification;
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
