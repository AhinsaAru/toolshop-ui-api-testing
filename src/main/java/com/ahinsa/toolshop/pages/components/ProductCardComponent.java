package com.ahinsa.toolshop.pages.components;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Represents one product card in the product grid; all lookups are scoped to that card. */
public class ProductCardComponent {
    private static final By NAME = By.cssSelector("[data-test='product-name']");
    private static final By PRICE = By.cssSelector("[data-test='product-price']");

    private final WebElement root;

    public ProductCardComponent(WebElement root) {
        this.root = root;
    }

    public String getName() {
        return root.findElement(NAME).getText().trim();
    }

    /** Parses the displayed price, e.g. "$14.15" becomes 14.15 (always 2 decimals, so prices compare equal). */
    public BigDecimal getPrice() {
        return new BigDecimal(root.findElement(PRICE).getText().replaceAll("[^0-9.]", "")).setScale(2);
    }

    /** Clicks the card; the caller (HomePage) returns the details page object. */
    public void open() {
        root.click();
    }

    /** The card is a link; its target is the product details page. */
    public String getDetailsUrl() {
        return root.getAttribute("href");
    }
}
