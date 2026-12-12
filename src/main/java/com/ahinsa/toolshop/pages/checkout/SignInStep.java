package com.ahinsa.toolshop.pages.checkout;

import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.pages.BasePage;
import com.ahinsa.toolshop.pages.components.HeaderComponent;
import java.util.List;
import org.openqa.selenium.By;

/** Represents step 2 of checkout: sign in, or continue as a guest. Same URL (/checkout) as the cart. */
public class SignInStep extends BasePage {
    // The tab has no data-test; its link target is fixed in the markup.
    private static final By GUEST_TAB = By.cssSelector("a[href='#guest-tab']");
    private static final By GUEST_EMAIL = By.cssSelector("[data-test='guest-email']");
    private static final By GUEST_FIRST_NAME = By.cssSelector("[data-test='guest-first-name']");
    private static final By GUEST_LAST_NAME = By.cssSelector("[data-test='guest-last-name']");
    private static final By GUEST_SUBMIT = By.cssSelector("[data-test='guest-submit']");
    private static final By PROCEED_AS_GUEST = By.cssSelector("[data-test='proceed-2-guest']");
    // Text paragraphs of the login/guest panel; the guest confirmation is one of them (no data-test).
    private static final By PANEL_TEXT = By.cssSelector("app-login .login-form-1 > p");

    public SignInStep() {
        waitForPageReady(GUEST_TAB);
    }

    /** Fills the guest form with the user's name and email; no account is created. */
    public SignInStep continueAsGuest(User guest) {
        click(GUEST_TAB);
        enterText(GUEST_EMAIL, guest.email());
        enterText(GUEST_FIRST_NAME, guest.firstName());
        enterText(GUEST_LAST_NAME, guest.lastName());
        click(GUEST_SUBMIT);
        waitForVisible(PROCEED_AS_GUEST);
        return this;
    }

    /** Visible text lines of the panel, e.g. "Continuing as guest: Qa Tester (x@example.com)". */
    public List<String> getPanelMessages() {
        return driver.findElements(PANEL_TEXT).stream()
                .filter(paragraph -> paragraph.isDisplayed())
                .map(paragraph -> paragraph.getText().trim())
                .toList();
    }

    /** Step 2 -> step 3 of the checkout wizard. */
    public BillingAddressStep proceedToBillingAddress() {
        click(PROCEED_AS_GUEST);
        return new BillingAddressStep();
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
