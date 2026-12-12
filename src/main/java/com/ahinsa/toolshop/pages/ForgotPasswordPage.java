package com.ahinsa.toolshop.pages;

import org.openqa.selenium.By;

/** Represents the Forgot Password page (/auth/forgot-password). On this demo site it resets the password to welcome02. */
public class ForgotPasswordPage extends BasePage {
    private static final By FORM = By.cssSelector("[data-test='forgot-password-form']");
    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By SUBMIT_BUTTON = By.cssSelector("[data-test='forgot-password-submit']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    // The success box has no data-test attribute (checked in the site's Angular template),
    // so it is found by its role and Bootstrap class, limited to this form.
    private static final By SUCCESS_MESSAGE = By.cssSelector("[data-test='forgot-password-form'] .alert-success[role='alert']");

    public ForgotPasswordPage open(String baseUrl) {
        driver.get(baseUrl + "/auth/forgot-password");
        waitForPageReady(FORM);
        return this;
    }

    /** Used when arriving from the login page link: waits until the form has rendered. */
    ForgotPasswordPage waitUntilLoaded() {
        waitForPageReady(FORM);
        return this;
    }

    /** Submits the form; the user stays on this page and a message appears below the button. */
    public ForgotPasswordPage requestNewPassword(String email) {
        enterText(EMAIL_INPUT, email);
        click(SUBMIT_BUTTON);
        return this;
    }

    /**
     * Text of the green box shown after a successful request. It follows a server round trip,
     * so it gets the page-load timeout rather than the short element wait.
     */
    public String getConfirmationMessage() {
        return waitForPageReady(SUCCESS_MESSAGE).getText().trim();
    }

    public String getEmailError() {
        return getText(EMAIL_ERROR);
    }
}
