package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.pages.account.AccountPage;
import com.ahinsa.toolshop.pages.components.HeaderComponent;
import org.openqa.selenium.By;

/** Represents the customer login page (/auth/login). */
public class LoginPage extends BasePage {
    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("[data-test='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("[data-test='login-submit']");
    private static final By LOGIN_ERROR = By.cssSelector("[data-test='login-error']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By PASSWORD_ERROR = By.cssSelector("[data-test='password-error']");

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/auth/login");
        waitForPageReady(EMAIL_INPUT);
        return this;
    }

    /** Successful login navigates away, so it returns the next page. */
    public AccountPage loginAs(String email, String password) {
        submitCredentials(email, password);
        return new AccountPage();
    }

    /** Failed login keeps the user here, so it returns this page. */
    public LoginPage attemptLoginWith(String email, String password) {
        submitCredentials(email, password);
        return this;
    }

    public String getLoginError() {
        return getText(LOGIN_ERROR);
    }

    public String getEmailError() {
        return getText(EMAIL_ERROR);
    }

    public String getPasswordError() {
        return getText(PASSWORD_ERROR);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }

    private void submitCredentials(String email, String password) {
        enterText(EMAIL_INPUT, email);
        enterText(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }
}
