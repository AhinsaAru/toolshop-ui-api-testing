package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.Address;
import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.pages.HomePage;
import com.ahinsa.toolshop.pages.checkout.BillingAddressStep;
import com.ahinsa.toolshop.pages.checkout.SignInStep;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains UI tests for the checkout wizard (cart -> sign in -> billing address -> payment).
 * These tests stop before payment, so no order is ever placed on the public site.
 */
public class CheckoutTests extends BaseUiTest {
    private static final String PRODUCT = "Pliers";

    private final ConfigReader config = new ConfigReader();

    @Test(description = "CHECKOUT-001: Continue checkout as a guest")
    public void guestCanContinueToBillingAddress() {
        // Synthetic identity on example.com; used only in the guest form, no account is registered.
        User guest = TestDataFactory.newCustomer();
        SignInStep signIn = openSignInStepWithOneProduct().continueAsGuest(guest);

        String expectedConfirmation = "Continuing as guest: " + guest.fullName() + " (" + guest.email() + ")";
        Assert.assertTrue(signIn.getPanelMessages().contains(expectedConfirmation),
                "The guest identity should be confirmed. Messages shown: " + signIn.getPanelMessages());

        BillingAddressStep billing = signIn.proceedToBillingAddress();
        Assert.assertTrue(billing.header().isSignInLinkDisplayed(),
                "Continuing as a guest should not sign the user in.");
    }

    @Test(description = "CHECKOUT-004: Prevent progression with incomplete billing address")
    public void incompleteBillingAddressCannotProceed() {
        Address address = TestDataFactory.newAddress();
        BillingAddressStep billing = openSignInStepWithOneProduct()
                .continueAsGuest(TestDataFactory.newCustomer())
                .proceedToBillingAddress();

        Assert.assertFalse(billing.isProceedEnabled(), "With every field empty, 'Proceed' should be disabled.");

        billing.enterStreetCityAndStateOnly(address);
        Assert.assertFalse(billing.isProceedEnabled(),
                "Without country, postal code and house number, 'Proceed' should stay disabled.");

        // Control check: the same button does enable once the address is complete.
        billing.enterAddress(address);
        Assert.assertTrue(billing.waitUntilProceedEnabled(),
                "With all six fields filled, 'Proceed' should become enabled.");
    }

    /** Shared setup for both tests: one product in a new guest cart, then step 2 of the wizard. */
    private SignInStep openSignInStepWithOneProduct() {
        return new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .openProduct(PRODUCT)
                .addToCart()
                .header()
                .openCart()
                .proceedToCheckout();
    }
}
