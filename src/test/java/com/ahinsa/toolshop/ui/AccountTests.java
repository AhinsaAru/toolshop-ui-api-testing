package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.pages.LoginPage;
import com.ahinsa.toolshop.pages.account.ProfilePage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Contains UI tests for account management. Each test signs in with its own throwaway account. */
public class AccountTests extends BaseUiTest {
    private static final List<String> PROFILE_LABELS = List.of(
            "First name", "Last name", "Email address", "Phone", "Street", "Postal code", "City", "State", "Country");

    private final ConfigReader config = new ConfigReader();

    @Test(description = "PROFILE-001: View the signed-in profile fields")
    public void profileShowsTheSignedInAccount() {
        User user = registerThrowawayCustomer();

        ProfilePage profile = new LoginPage()
                .open(config.getRequiredProperty("base.url"))
                .loginAs(user.email(), user.password())
                .header()
                .openMyProfile();

        Assert.assertEquals(profile.getPageTitle(), "Profile", "The profile page title should be shown.");
        Assert.assertEquals(profile.getFieldLabels(), PROFILE_LABELS, "All profile fields should be shown, in order.");
        Assert.assertEquals(profile.getFirstName(), user.firstName(), "First name should be the registered one.");
        Assert.assertEquals(profile.getLastName(), user.lastName(), "Last name should be the registered one.");
        Assert.assertEquals(profile.getEmail(), user.email(), "Email should be the signed-in account's email.");
    }
}
