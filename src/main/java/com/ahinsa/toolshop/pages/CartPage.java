package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.pages.checkout.SignInStep;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Represents step 1 of checkout, the shopping cart (/checkout). Rows are found by product name. */
public class CartPage extends BasePage {
    private static final By PRODUCT_TITLE = By.cssSelector("[data-test='product-title']");
    private static final By QUANTITY = By.cssSelector("[data-test='product-quantity']");
    private static final By UNIT_PRICE = By.cssSelector("[data-test='product-price']");
    private static final By LINE_TOTAL = By.cssSelector("[data-test='line-price']");
    private static final By CART_TOTAL = By.cssSelector("[data-test='cart-total']");
    private static final By PROCEED_TO_SIGN_IN = By.cssSelector("[data-test='proceed-1']");
    // No data-test on these two; the button class and the component tag are the most stable hooks.
    private static final By REMOVE_BUTTON = By.cssSelector("a.btn-danger");
    private static final By EMPTY_CART_MESSAGE = By.cssSelector("app-cart > p");
    // Relative XPath (not absolute): from a product title up to its own table row.
    private static final By ROW_OF_TITLE = By.xpath("./ancestor::tr");
    // GET .../carts/{id} (the reload), but not .../carts/{id}/product/quantity (the update itself).
    private static final String CART_RELOAD_REQUEST = "/carts/[^/?]+$";
    private static final String QUANTITY_UPDATE_REQUEST = "/carts/[^/?]+/product/quantity";

    private String lastNotification;

    public CartPage() {
        waitForUrlContaining("/checkout");
    }

    public List<String> getProductNames() {
        waitForPageReady(PRODUCT_TITLE);
        return driver.findElements(PRODUCT_TITLE).stream().map(title -> title.getText().trim()).toList();
    }

    public int getQuantity(String productName) {
        return Integer.parseInt(row(productName).findElement(QUANTITY).getAttribute("value"));
    }

    public BigDecimal getUnitPrice(String productName) {
        return money(row(productName).findElement(UNIT_PRICE).getText());
    }

    public BigDecimal getLineTotal(String productName) {
        return money(row(productName).findElement(LINE_TOTAL).getText());
    }

    public BigDecimal getCartTotal() {
        return money(getText(CART_TOTAL));
    }

    /**
     * Changes a row's quantity. Measured order on the live site: leaving the field sends
     * PUT /carts/{id}/product/quantity, the "updated" notification appears, then GET /carts/{id}
     * reloads the cart and only then the cart total changes. So the notification alone is too early;
     * wait for the reload request and for the total to settle.
     */
    public CartPage changeQuantity(String productName, int quantity) {
        By quantityField = By.cssSelector("#" + row(productName).findElement(QUANTITY).getAttribute("id"));
        lastNotification = performAndGetNewToast(
                () -> replaceValueAndLeaveField(quantityField, String.valueOf(quantity)));
        waitForRequestStartedAfter(QUANTITY_UPDATE_REQUEST, CART_RELOAD_REQUEST);
        waitForStableText(CART_TOTAL);
        return this;
    }

    /** Clicks the row's red "X" button and keeps the notification it shows (e.g. "Product deleted."). */
    public CartPage removeProduct(String productName) {
        WebElement removeButton = row(productName).findElement(REMOVE_BUTTON);
        lastNotification = performAndGetNewToast(removeButton::click);
        return this;
    }

    /** The text shown when the cart has no rows, e.g. "The cart is empty. Nothing to display.". */
    public String getEmptyCartMessage() {
        return getText(EMPTY_CART_MESSAGE);
    }

    /** Step 1 -> step 2 of the checkout wizard. */
    public SignInStep proceedToCheckout() {
        click(PROCEED_TO_SIGN_IN);
        return new SignInStep();
    }

    /** The notification shown by the last changeQuantity() or removeProduct(). */
    public String getLastNotification() {
        return lastNotification;
    }

    private WebElement row(String productName) {
        waitForPageReady(PRODUCT_TITLE);
        return driver.findElements(PRODUCT_TITLE).stream()
                .filter(title -> title.getText().trim().equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No cart row for product: " + productName))
                .findElement(ROW_OF_TITLE);
    }

    /** "$36.03" becomes 36.03. */
    private static BigDecimal money(String text) {
        return new BigDecimal(text.replaceAll("[^0-9.]", "")).setScale(2);
    }
}
