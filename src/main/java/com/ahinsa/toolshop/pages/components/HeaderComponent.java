package com.ahinsa.toolshop.pages.components;

import com.ahinsa.toolshop.pages.BasePage;
import com.ahinsa.toolshop.pages.CartPage;
import com.ahinsa.toolshop.pages.account.ProfilePage;
import org.openqa.selenium.By;

/** Represents the shared site header: sign-in link and signed-in user menu. */
public class HeaderComponent extends BasePage {
    private static final By SIGN_IN_LINK = By.cssSelector("[data-test='nav-sign-in']");
    private static final By USER_MENU = By.cssSelector("[data-test='nav-menu']");
    private static final By CART_LINK = By.cssSelector("[data-test='nav-cart']");
    private static final By CART_COUNT = By.cssSelector("[data-test='cart-quantity']");
    private static final By MY_PROFILE_LINK = By.cssSelector("[data-test='nav-my-profile']");

    /** Waits for the user menu, which renders a moment after the account page itself. */
    public String getSignedInUserName() {
        return getText(USER_MENU);
    }

    public boolean isSignInLinkDisplayed() {
        return isDisplayedNow(SIGN_IN_LINK);
    }

    /** The red badge on the cart icon; it appears a moment after a product is added. */
    public int getCartItemCount() {
        return Integer.parseInt(getText(CART_COUNT));
    }

    /** The "added to cart" notification covers the cart icon until it fades, so wait for it first. */
    public CartPage openCart() {
        waitForNotificationsToDisappear();
        click(CART_LINK);
        return new CartPage();
    }

    /** User menu (the signed-in name) -> "My profile". */
    public ProfilePage openMyProfile() {
        click(USER_MENU);
        click(MY_PROFILE_LINK);
        return new ProfilePage();
    }
}
