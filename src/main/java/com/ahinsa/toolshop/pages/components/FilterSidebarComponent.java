package com.ahinsa.toolshop.pages.components;

import com.ahinsa.toolshop.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

/** Represents the product filter sidebar: category checkboxes and the price-range slider. */
public class FilterSidebarComponent extends BasePage {
    private static final By FILTER_LABELS = By.cssSelector("div[data-test='filters'] label");
    private static final By CHECKBOX = By.cssSelector("input[type='checkbox']");
    private static final By PRICE_MIN_HANDLE = By.cssSelector(".ngx-slider-pointer-min");
    private static final By PRICE_MAX_HANDLE = By.cssSelector(".ngx-slider-pointer-max");

    /**
     * Ticks a category by its visible label. The checkbox data-test ids contain database ids
     * that change when the demo data is regenerated, so the label text is the stable locator.
     * Categories load separately from products, so wait for this specific label, not just any label.
     */
    public FilterSidebarComponent checkCategory(String categoryName) {
        WebElement label = waitUntil(webDriver -> webDriver.findElements(FILTER_LABELS).stream()
                .filter(candidate -> candidate.getText().trim().equals(categoryName))
                .findFirst()
                .orElse(null));
        label.findElement(CHECKBOX).click();
        return this;
    }

    /** Moves the lower handle to the slider minimum with the Home key (one request, no dragging). */
    public FilterSidebarComponent movePriceMinToLowest() {
        waitForClickable(PRICE_MIN_HANDLE).sendKeys(Keys.HOME);
        return this;
    }

    /** Moves the upper handle to the slider maximum with the End key. */
    public FilterSidebarComponent movePriceMaxToHighest() {
        waitForClickable(PRICE_MAX_HANDLE).sendKeys(Keys.END);
        return this;
    }

    /** Moves the lower handle up one large step with the Page Up key (20 on the 0-200 slider). */
    public FilterSidebarComponent raisePriceMin() {
        waitForClickable(PRICE_MIN_HANDLE).sendKeys(Keys.PAGE_UP);
        return this;
    }

    public int getPriceMin() {
        return Integer.parseInt(waitForVisible(PRICE_MIN_HANDLE).getAttribute("aria-valuenow"));
    }

    public int getPriceMax() {
        return Integer.parseInt(waitForVisible(PRICE_MAX_HANDLE).getAttribute("aria-valuenow"));
    }
}
