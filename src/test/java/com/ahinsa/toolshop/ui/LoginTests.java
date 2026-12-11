package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.dataproviders.AuthDataProvider;
import com.ahinsa.toolshop.dataproviders.LoginData;
import com.ahinsa.toolshop.pages.LoginPage;
import com.ahinsa.toolshop.pages.account.AccountPage;
import org.testng.Assert;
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
}
