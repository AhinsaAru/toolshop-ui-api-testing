package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.pages.CartPage;
import com.ahinsa.toolshop.pages.HomePage;
import com.ahinsa.toolshop.pages.ProductDetailsPage;
import java.math.BigDecimal;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains UI tests for the shopping cart.
 * Each test starts in a new browser, so the guest cart is always empty at the start.
 */
public class CartTests extends BaseUiTest {
    private static final String PRODUCT = "Pliers";

    private final ConfigReader config = new ConfigReader();

    @Test(description = "CART-001: Add a product and verify the cart row")
    public void addedProductAppearsInCart() {
        ProductDetailsPage details = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT);
        BigDecimal unitPrice = details.getUnitPrice();

        details.addToCart();
        Assert.assertEquals(details.getLastNotification(), "Product added to shopping cart.",
                "Adding to cart should be confirmed.");
        Assert.assertEquals(details.header().getCartItemCount(), 1, "The cart badge should show 1 item.");

        CartPage cart = details.header().openCart();
        Assert.assertEquals(cart.getProductNames(), List.of(PRODUCT), "The cart should contain only the added product.");
        Assert.assertEquals(cart.getQuantity(PRODUCT), 1, "The default quantity should be 1.");
        Assert.assertEquals(cart.getUnitPrice(PRODUCT), unitPrice, "Cart unit price should match the product page.");
        Assert.assertEquals(cart.getLineTotal(PRODUCT), unitPrice, "Line total for quantity 1 should equal the unit price.");
        Assert.assertEquals(cart.getCartTotal(), unitPrice, "Cart total should equal the only line total.");
    }

    @Test(description = "CART-002: Update cart quantity and verify totals")
    public void changingQuantityUpdatesTotals() {
        int newQuantity = 3;
        CartPage cart = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT)
                .addToCart()
                .header()
                .openCart();
        BigDecimal unitPrice = cart.getUnitPrice(PRODUCT);
        BigDecimal expectedTotal = unitPrice.multiply(BigDecimal.valueOf(newQuantity));

        cart.changeQuantity(PRODUCT, newQuantity);

        Assert.assertEquals(cart.getLastNotification(), "Product quantity updated.",
                "Changing the quantity should be confirmed.");
        Assert.assertEquals(cart.getQuantity(PRODUCT), newQuantity, "The row should show the new quantity.");
        Assert.assertEquals(cart.getLineTotal(PRODUCT), expectedTotal, "Line total should be unit price x quantity.");
        Assert.assertEquals(cart.getCartTotal(), expectedTotal, "Cart total should equal the only line total.");
    }

    @Test(description = "CART-003: Remove a product and verify the empty state")
    public void removingTheOnlyProductEmptiesTheCart() {
        CartPage cart = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT)
                .addToCart()
                .header()
                .openCart();

        cart.removeProduct(PRODUCT);

        Assert.assertEquals(cart.getLastNotification(), "Product deleted.", "Removing should be confirmed.");
        Assert.assertEquals(cart.getEmptyCartMessage(), "The cart is empty. Nothing to display.",
                "An empty cart should say so.");
    }
}
