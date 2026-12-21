package com.ahinsa.toolshop.pages.checkout;

import com.ahinsa.toolshop.pages.BasePage;
import org.openqa.selenium.By;

/** Represents the order confirmation shown after the order is placed. The URL stays /checkout. */
public class OrderConfirmationPage extends BasePage {
    // No data-test on this element; its id is the most stable hook.
    private static final By CONFIRMATION = By.id("order-confirmation");

    public OrderConfirmationPage() {
        waitForPageReady(CONFIRMATION);
    }

    /** The confirmation text, which includes the invoice number. */
    public String getMessage() {
        return getText(CONFIRMATION);
    }
}
