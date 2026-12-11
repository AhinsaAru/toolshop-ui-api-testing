package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.RegistrationField;
import com.ahinsa.toolshop.data.models.RegistrationForm;
import com.ahinsa.toolshop.dataproviders.RegistrationData;
import com.ahinsa.toolshop.dataproviders.RegistrationDataProvider;
import com.ahinsa.toolshop.pages.RegisterPage;
import com.ahinsa.toolshop.pages.account.AccountPage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains UI tests for customer registration.
 * Negative rows come from registration-negative.json: each breaks exactly one field of a valid form.
 */
public class RegistrationTests extends BaseUiTest {
    private final ConfigReader config = new ConfigReader();

    @Test(dataProvider = "invalidRegistrations", dataProviderClass = RegistrationDataProvider.class,
            description = "REG-002/003/004/005: Invalid registrations are rejected on the broken field")
    public void invalidRegistrationIsRejected(RegistrationData data) {
        RegistrationForm form = TestDataFactory.newRegistrationForm().with(data.field(), data.value());

        RegisterPage registerPage = new RegisterPage()
                .open(config.getRequiredProperty("base.url"))
                .fillForm(form)
                .submitExpectingErrors();

        Assert.assertEquals(registerPage.getFieldsWithErrors(), List.of(data.field()),
                data + " - only the broken field should show a validation message.");
        if (data.expectedError() != null) {
            String actualError = registerPage.getErrorFor(data.field());
            Assert.assertTrue(actualError.contains(data.expectedError()),
                    data + " - expected message containing '" + data.expectedError()
                            + "' but was '" + actualError + "'.");
        }
        Assert.assertTrue(registerPage.isOnRegisterPage(),
                data + " - registration should not complete; user should stay on the register page.");
    }

    @Test(description = "REG-004: An 8-character password that meets every rule is accepted")
    public void eightCharacterPasswordIsAccepted() {
        RegistrationForm form = TestDataFactory.newRegistrationForm()
                .with(RegistrationField.PASSWORD, TestDataFactory.compliantPassword(8));

        AccountPage accountPage = new RegisterPage()
                .open(config.getRequiredProperty("base.url"))
                .fillForm(form)
                .submit()
                .loginAs(form.email(), form.password());

        Assert.assertEquals(accountPage.getPageTitle(), "My account",
                "The account registered with an 8-character password should be able to log in.");
    }
}
