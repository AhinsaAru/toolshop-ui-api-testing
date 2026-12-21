package com.ahinsa.toolshop.pages.checkout;

import com.ahinsa.toolshop.data.models.Address;
import com.ahinsa.toolshop.pages.BasePage;
import com.ahinsa.toolshop.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Represents step 3 of checkout: the billing address. Observed on the live site:
 * "Proceed to checkout" stays disabled until all six fields are filled.
 */
public class BillingAddressStep extends BasePage {
    private static final By COUNTRY = By.cssSelector("[data-test='country']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postal_code']");
    private static final By HOUSE_NUMBER = By.cssSelector("[data-test='house_number']");
    private static final By STREET = By.cssSelector("[data-test='street']");
    private static final By CITY = By.cssSelector("[data-test='city']");
    private static final By STATE = By.cssSelector("[data-test='state']");
    private static final By PROCEED_TO_PAYMENT = By.cssSelector("[data-test='proceed-3']");

    public BillingAddressStep() {
        waitForPageReady(STREET);
    }

    /** Fills only street, city and state, leaving country, postal code and house number empty. */
    public BillingAddressStep enterStreetCityAndStateOnly(Address address) {
        enterText(STREET, address.street());
        enterText(CITY, address.city());
        enterText(STATE, address.state());
        return this;
    }

    /** Fills all six fields. */
    public BillingAddressStep enterAddress(Address address) {
        enterStreetCityAndStateOnly(address);
        new Select(waitForClickable(COUNTRY)).selectByValue(address.countryCode());
        enterText(POSTAL_CODE, address.postalCode());
        enterText(HOUSE_NUMBER, address.houseNumber());
        return this;
    }

    public boolean isProceedEnabled() {
        return waitForVisible(PROCEED_TO_PAYMENT).isEnabled();
    }

    /** Waits for the button to become enabled (the form validates as you type); false if it never does. */
    public boolean waitUntilProceedEnabled() {
        try {
            return waitUntil(webDriver -> isProceedEnabled());
        } catch (org.openqa.selenium.TimeoutException exception) {
            return false;
        }
    }

    /** Step 3 -> step 4 of the checkout wizard. */
    public PaymentStep proceedToPayment() {
        click(PROCEED_TO_PAYMENT);
        return new PaymentStep();
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
