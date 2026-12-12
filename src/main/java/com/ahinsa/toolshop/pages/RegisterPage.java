package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.data.models.RegistrationField;
import com.ahinsa.toolshop.data.models.RegistrationForm;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Represents the customer registration page (/auth/register). Observed on the live site:
 * every field has data-test="<name>" and its message data-test="<name>-error";
 * invalid input is rejected in the browser, and a valid form redirects to /auth/login.
 */
public class RegisterPage extends BasePage {
    private static final Map<RegistrationField, By> INPUTS = new EnumMap<>(RegistrationField.class);
    private static final Map<RegistrationField, By> ERRORS = new EnumMap<>(RegistrationField.class);
    private static final By REGISTER_BUTTON = By.cssSelector("[data-test='register-submit']");
    private static final By ANY_ERROR = By.cssSelector("form [data-test$='-error']");
    // From the page's Angular template: five labels (Weak .. Excellent); the current one gets class "active".
    // No data-test attribute exists, so CSS classes are used.
    private static final By ACTIVE_STRENGTH_LABEL = By.cssSelector(".password-strength .strength-labels span.active");

    static {
        locate(RegistrationField.FIRST_NAME, "first-name");
        locate(RegistrationField.LAST_NAME, "last-name");
        locate(RegistrationField.DATE_OF_BIRTH, "dob");
        locate(RegistrationField.COUNTRY, "country");
        locate(RegistrationField.POSTAL_CODE, "postal_code");
        locate(RegistrationField.HOUSE_NUMBER, "house_number");
        locate(RegistrationField.STREET, "street");
        locate(RegistrationField.CITY, "city");
        locate(RegistrationField.STATE, "state");
        locate(RegistrationField.PHONE, "phone");
        locate(RegistrationField.EMAIL, "email");
        locate(RegistrationField.PASSWORD, "password");
    }

    private static void locate(RegistrationField field, String dataTest) {
        INPUTS.put(field, By.cssSelector("[data-test='" + dataTest + "']"));
        ERRORS.put(field, By.cssSelector("[data-test='" + dataTest + "-error']"));
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/auth/register");
        waitForPageReady(INPUTS.get(RegistrationField.FIRST_NAME));
        return this;
    }

    /**
     * Types every value in form order; an empty value leaves that field blank.
     * Fields are filled top to bottom, so the address lookup has finished (and filled street,
     * city and state) before those three are typed or cleared.
     */
    public RegisterPage fillForm(RegistrationForm form) {
        for (RegistrationField field : RegistrationField.values()) {
            String value = form.valueOf(field);
            boolean blank = value == null || value.isEmpty();
            if (field == RegistrationField.COUNTRY) {
                if (!blank) {
                    new Select(waitForClickable(INPUTS.get(field))).selectByValue(value);
                }
            } else if (blank) {
                clearField(INPUTS.get(field));
            } else {
                enterText(INPUTS.get(field), value);
            }
            if (field == RegistrationField.HOUSE_NUMBER) {
                waitForAddressLookup(form);
            }
        }
        return this;
    }

    /** Replaces the password field's value with the given text. */
    public RegisterPage enterPassword(String password) {
        enterText(INPUTS.get(RegistrationField.PASSWORD), password);
        return this;
    }

    /** Types extra keys at the end of the password field, as a user typing one key at a time. */
    public RegisterPage typeMoreIntoPassword(String keys) {
        waitForClickable(INPUTS.get(RegistrationField.PASSWORD)).sendKeys(keys);
        return this;
    }

    /** The highlighted strength label (e.g. "Moderate"), or "" when no label is highlighted. */
    public String getPasswordStrength() {
        return waitForStableTextOrEmpty(ACTIVE_STRENGTH_LABEL);
    }

    /** A valid form navigates to the login page, so it returns the next page. */
    public LoginPage submit() {
        click(REGISTER_BUTTON);
        waitForUrlContaining("/auth/login");
        return new LoginPage();
    }

    /** An invalid form keeps the user here: waits until at least one field message is shown. */
    public RegisterPage submitExpectingErrors() {
        click(REGISTER_BUTTON);
        waitForVisible(ANY_ERROR);
        return this;
    }

    /** The fields that currently show a validation message, in form order. */
    public List<RegistrationField> getFieldsWithErrors() {
        return Arrays.stream(RegistrationField.values())
                .filter(field -> isDisplayedNow(ERRORS.get(field)))
                .toList();
    }

    public String getErrorFor(RegistrationField field) {
        return getText(ERRORS.get(field));
    }

    public boolean isOnRegisterPage() {
        return driver.getCurrentUrl().contains("/auth/register");
    }

    /**
     * Observed on the live site: with country, postal code and house number entered, the page calls
     * GET /postcode-lookup?country=..&postcode=..&house_number=.. and overwrites street, city and
     * state. It fires that request twice (about 80 ms apart, each taking up to ~3 s), so we wait
     * until both have completed; otherwise the second response overwrites a field we just typed or cleared.
     */
    private void waitForAddressLookup(RegistrationForm form) {
        if (isBlank(form.countryCode()) || isBlank(form.postalCode()) || isBlank(form.houseNumber())) {
            return;
        }
        String lookupForThisAddress = "/postcode-lookup\\?.*house_number=" + escapeRegex(form.houseNumber()) + "(&|$)";
        waitForRequestsToSettle(lookupForThisAddress);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }

    /** Escapes regex symbols; the pattern runs in the browser's JavaScript RegExp, which has no \Q..\E. */
    private static String escapeRegex(String text) {
        return text.replaceAll("\\W", "\\\\$0");
    }
}
