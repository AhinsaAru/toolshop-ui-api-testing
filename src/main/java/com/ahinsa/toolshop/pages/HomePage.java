package com.ahinsa.toolshop.pages;

import org.openqa.selenium.By;

/** Represents the product-list home page. */
public class HomePage extends BasePage {
    private static final By FIRST_PRODUCT_NAME = By.cssSelector("[data-test='product-name']");

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        return this;
    }

    public String getFirstProductName() {
        return getText(FIRST_PRODUCT_NAME);
    }
}
