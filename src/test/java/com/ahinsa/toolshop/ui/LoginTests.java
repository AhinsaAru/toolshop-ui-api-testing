package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.dataproviders.AuthDataProvider;
import com.ahinsa.toolshop.dataproviders.LoginData;
import com.ahinsa.toolshop.pages.LoginPage;
import com.ahinsa.toolshop.pages.account.AccountPage;
import java.time.Duration;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Contains UI tests for customer login.
 * Tests that touch a real account use registerThrowawayCustomer() from BaseUiTest (hybrid setup).
 */
public class LoginTests extends BaseUiTest {
    private final ConfigReader config = new ConfigReader();

    @Test(description = "LOGIN-001: Sign in with valid account credentials")
    public void validCustomerCanLogIn() {
        User user = registerThrowawayCustomer();

        AccountPage accountPage = new LoginPage()
                .open(config.getRequiredProperty("base.url"))
                .loginAs(user.email(), user.password());

        Assert.assertEquals(accountPage.getPageTitle(), "My account",
                "After a valid login the account page title should be shown.");
        Assert.assertEquals(accountPage.header().getSignedInUserName(), user.fullName(),
                "After a valid login the header should show the signed-in user's name.");
        Assert.assertFalse(accountPage.header().isSignInLinkDisplayed(),
                "After a valid login the 'Sign in' link should no longer be shown.");
    }

    @Test(dataProvider = "invalidLogins", dataProviderClass = AuthDataProvider.class,
            description = "LOGIN-002/003/004/005: Invalid logins are rejected with the right message")
    public void invalidLoginIsRejected(LoginData data) {
        String email = data.needsRegisteredAccount() ? registerThrowawayCustomer().email() : data.email();

        LoginPage loginPage = new LoginPage()
                .open(config.getRequiredProperty("base.url"))
                .attemptLoginWith(email, data.password());

        if (data.expectedLoginError() != null) {
            Assert.assertEquals(loginPage.getLoginError(), data.expectedLoginError(),
                    data + " - wrong login error message.");
        }
        if (data.expectedEmailError() != null) {
            Assert.assertEquals(loginPage.getEmailError(), data.expectedEmailError(),
                    data + " - wrong email field error.");
        }
        if (data.expectedPasswordError() != null) {
            Assert.assertEquals(loginPage.getPasswordError(), data.expectedPasswordError(),
                    data + " - wrong password field error.");
        }
        Assert.assertTrue(loginPage.header().isSignInLinkDisplayed(),
                data + " - user should still be signed out.");
    }

    /*
     * Only the first step of Google sign-in is automated: the popup must open on Google's account page.
     * Choosing an account (LOGIN-009/010) stays manual - Google blocks automated browsers.
     */
    @Test(description = "LOGIN-008: Sign in with Google opens Google account selection")
    public void googleSignInOpensGoogleAccountSelection() {
        LoginPage loginPage = new LoginPage().open(config.getRequiredProperty("base.url"));

        String popupUrl = loginPage.openGoogleSignInPopupAndGetUrl();

        Assert.assertTrue(popupUrl.startsWith("https://accounts.google.com/"),
                "Sign in with Google should open Google's account page, but the popup ended at: " + popupUrl);
        Assert.assertTrue(loginPage.header().isSignInLinkDisplayed(),
                "Opening the Google popup must not sign the user in to Toolshop.");
    }

    /*
     * Manual-assisted: a person types the Google email and password in the popup; the test then checks
     * the result. It cannot run unattended (CI, headless), so it is skipped unless -Dgoogle.manual=true.
     * Known defect: docs/bug-reports/google-signin-duplicate-entry.md - expected to FAIL until fixed.
     */
    @Test(description = "LOGIN-010: Google sign-in with an email already registered on Toolshop")
    public void googleSignInWithAlreadyRegisteredEmail() {
        if (!Boolean.getBoolean("google.manual")) {
            throw new SkipException("Needs a person to sign in to Google: run with -Dgoogle.manual=true. "
                    + "Known defect: docs/bug-reports/google-signin-duplicate-entry.md");
        }
        LoginPage loginPage = new LoginPage().open(config.getRequiredProperty("base.url"));

        String popupError = loginPage.signInWithGoogleByHand(Duration.ofMinutes(3));

        Assert.assertEquals(popupError, "",
                "Google sign-in should complete, but the popup stayed open and showed: " + popupError);
        Assert.assertFalse(loginPage.header().getSignedInUserName().isEmpty(),
                "After Google sign-in the header should show the signed-in user's name.");
    }
}
