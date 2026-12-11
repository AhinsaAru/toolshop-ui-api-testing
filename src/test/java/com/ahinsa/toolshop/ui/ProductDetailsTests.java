package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.pages.HomePage;
import com.ahinsa.toolshop.pages.ProductDetailsPage;
import com.ahinsa.toolshop.pages.components.ProductCardComponent;
import java.math.BigDecimal;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Contains UI tests for product details. */
public class ProductDetailsTests extends BaseUiTest {
    private static final String PRODUCT = "Pliers";
    private static final String MAX_QUANTITY_WARNING = "You can order at most 99 of this product.";

    private final ConfigReader config = new ConfigReader();

    @Test(description = "PDP-001: Verify product information and specifications")
    public void productDetailsMatchTheCatalogCard() {
        HomePage homePage = new HomePage().open(config.getRequiredProperty("base.url"));
        // Compare with the live catalog card instead of hard-coding a price that can change.
        BigDecimal catalogPrice = homePage.getProductCards().stream()
                .filter(card -> card.getName().equals(PRODUCT))
                .findFirst()
                .map(ProductCardComponent::getPrice)
                .orElseThrow(() -> new AssertionError("Catalog should list '" + PRODUCT + "'."));

        ProductDetailsPage details = homePage.openProduct(PRODUCT);
        Map<String, String> specs = details.getSpecifications();

        Assert.assertEquals(details.getProductName(), PRODUCT, "Details page should show the selected product.");
        Assert.assertEquals(details.getUnitPrice(), catalogPrice, "Details price should match the catalog card price.");
        Assert.assertEquals(details.getCategory(), PRODUCT, "Pliers should be in the 'Pliers' category.");
        Assert.assertFalse(details.getBrand().isBlank(), "A brand should be shown.");
        Assert.assertFalse(details.getDescription().isBlank(), "A description should be shown.");
        Assert.assertTrue(details.isCo2RatingDisplayed(), "The CO2 rating should be shown.");
        Assert.assertEquals(details.getSpecificationsTitle(), "Specifications", "The specifications table should have its title.");
        Assert.assertFalse(specs.isEmpty(), "At least one specification should be listed.");
        specs.forEach((name, value) -> {
            Assert.assertFalse(name.isBlank(), "Every specification should have a name.");
            Assert.assertFalse(value.isBlank(), "Specification '" + name + "' should have a value.");
        });
    }

    @Test(description = "PDP-002: Quantity buttons cannot go below 1 or above 99 (BVA)")
    public void quantityButtonsStayWithinLimits() {
        ProductDetailsPage details = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT);

        details.decreaseQuantity();
        Assert.assertEquals(details.getQuantity(), 1, "'-' at the minimum (1) should keep the quantity at 1.");

        details.typeQuantity("98").increaseQuantity();
        Assert.assertEquals(details.getQuantity(), 99, "'+' from 98 should reach the maximum (99).");
        details.increaseQuantity();
        Assert.assertEquals(details.getQuantity(), 99, "'+' at the maximum (99) should keep the quantity at 99.");
    }

    /** Boundary value analysis: each limit and the value just outside it. Columns: typed value, expected value. */
    @DataProvider(name = "typedQuantities")
    public Object[][] typedQuantities() {
        return new Object[][] {
            {"0", 1},    // just below the minimum -> corrected to 1
            {"1", 1},    // minimum
            {"99", 99},  // maximum
        };
    }

    @Test(dataProvider = "typedQuantities",
            description = "PDP-002: Typed quantities at and below the limits are kept within 1-99 (BVA)")
    public void typedQuantityIsKeptWithinLimits(String typed, int expected) {
        ProductDetailsPage details = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT)
                .typeQuantity(typed);

        Assert.assertEquals(details.getQuantity(), expected,
                "Typing " + typed + " should leave the quantity at " + expected + ".");
    }

    @Test(description = "PDP-002: Typing 100 (just above the maximum) is corrected to 99 with a warning (BVA)")
    public void typedQuantityAboveMaximumShowsWarning() {
        ProductDetailsPage details = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT)
                .typeQuantityExpectingWarning("100");

        Assert.assertEquals(details.getQuantity(), 99, "Typing 100 should be corrected to the maximum, 99.");
        Assert.assertEquals(details.getLastNotification(), MAX_QUANTITY_WARNING,
                "Typing more than 99 should explain the limit.");
    }
}
