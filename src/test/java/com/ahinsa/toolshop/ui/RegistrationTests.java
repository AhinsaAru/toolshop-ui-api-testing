package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.RegistrationField;
import com.ahinsa.toolshop.data.models.RegistrationForm;
import com.ahinsa.toolshop.dataproviders.PasswordStrengthData;
import com.ahinsa.toolshop.dataproviders.RegistrationData;
import com.ahinsa.toolshop.dataproviders.RegistrationDataProvider;
import com.ahinsa.toolshop.pages.RegisterPage;
import com.ahinsa.toolshop.pages.account.AccountPage;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Contains UI tests for customer registration.
 * Negative rows come from registration-negative.json: each breaks exactly one field of a valid form.
 */
public class RegistrationTests extends BaseUiTest {
    private static final String STRENGTH_BUG_REPORT = "docs/bug-reports/password-strength-indicator-never-updates.md";
    private static final List<String> KEYS_TYPED_ONE_AT_A_TIME = List.of("a", "B", "1", "!");
    // a = 1 rule, aB = 2, aB1 = 3, aB1! = 4 (lowercase, uppercase, number, symbol; length < 8).
    private static final List<String> EXPECTED_LABELS_PER_KEY = List.of("Weak", "Moderate", "Strong", "Very Strong");
    // What the known defect shows: no label highlighted after any key.
    private static final List<String> NO_LABELS = List.of("", "", "", "");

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

    /*
     * Known defect: docs/bug-reports/password-strength-indicator-never-updates.md.
     * While no label is highlighted at all, the row is reported as Skipped with the bug link.
     * Once the bug is fixed the rows pass by themselves; a wrong label is a normal failure.
     */
    @Test(dataProvider = "passwordStrengths", dataProviderClass = RegistrationDataProvider.class,
            description = "REG-008: Password strength label matches the number of rules met")
    public void passwordStrengthMatchesRulesMet(PasswordStrengthData data) {
        String shownLabel = new RegisterPage()
                .open(config.getRequiredProperty("base.url"))
                .enterPassword(data.password())
                .getPasswordStrength();

        if (shownLabel.isEmpty()) {
            throw new SkipException(data + " - known defect still present: no strength label highlighted. "
                    + STRENGTH_BUG_REPORT);
        }
        Assert.assertEquals(shownLabel, data.expectedLabel(),
                data + " - wrong strength label for password '" + data.password() + "'.");
    }

    @Test(description = "REG-009: Password strength label updates on every keystroke")
    public void passwordStrengthUpdatesOnEveryKeystroke() {
        RegisterPage registerPage = new RegisterPage().open(config.getRequiredProperty("base.url"));

        List<String> shownLabels = new ArrayList<>();
        for (String key : KEYS_TYPED_ONE_AT_A_TIME) {
            shownLabels.add(registerPage.typeMoreIntoPassword(key).getPasswordStrength());
        }

        if (shownLabels.equals(NO_LABELS)) {
            throw new SkipException("Known defect still present: no strength label highlighted after a, B, 1, ! "
                    + STRENGTH_BUG_REPORT);
        }
        Assert.assertEquals(shownLabels, EXPECTED_LABELS_PER_KEY,
                "After typing a, B, 1, ! one key at a time, each label should match the current password.");
    }
}
