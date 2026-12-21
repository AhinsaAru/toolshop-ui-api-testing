package com.ahinsa.toolshop.pages.checkout;

import com.ahinsa.toolshop.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * Represents step 4 of checkout: payment. Observed on the live site: one button does two jobs. It first reads
 * "Check payment"; after the payment is accepted it reads "Confirm", and only that second click places the order.
 */
public class PaymentStep extends BasePage {
    private static final By PAYMENT_METHOD = By.cssSelector("[data-test='payment-method']");
    private static final By FINISH = By.cssSelector("[data-test='finish']");
    private static final By SUCCESS_MESSAGE = By.cssSelector("[data-test='payment-success-message']");

    public PaymentStep() {
        waitForPageReady(PAYMENT_METHOD);
    }

    /** Chooses cash on delivery (no card details needed) and checks the payment. No order is placed yet. */
    public PaymentStep payByCashOnDelivery() {
        new Select(waitForClickable(PAYMENT_METHOD)).selectByValue("cash-on-delivery");
        click(FINISH);
        waitForVisible(SUCCESS_MESSAGE);
        return this;
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_MESSAGE);
    }

    /** Places the order. Waits for the button to read "Confirm", so the payment check is never sent twice. */
    public OrderConfirmationPage confirmOrder() {
        waitUntil(ExpectedConditions.textToBe(FINISH, "Confirm"));
        click(FINISH);
        return new OrderConfirmationPage();
    }
}
