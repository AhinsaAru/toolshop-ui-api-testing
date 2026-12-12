package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.pages.account.AccountPage;
import com.ahinsa.toolshop.pages.components.HeaderComponent;
import java.time.Duration;
import org.openqa.selenium.By;

/** Represents the customer login page (/auth/login). */
public class LoginPage extends BasePage {
    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("[data-test='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("[data-test='login-submit']");
    private static final By LOGIN_ERROR = By.cssSelector("[data-test='login-error']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By PASSWORD_ERROR = By.cssSelector("[data-test='password-error']");
    private static final By FORGOT_PASSWORD_LINK = By.cssSelector("[data-test='forgot-password-link']");
    // The button has no data-test or id attribute, so its CSS class is the most stable locator.
    private static final By GOOGLE_SIGN_IN_BUTTON = By.cssSelector("button.google-sign-in-button");
    private static final String GOOGLE_ACCOUNTS_URL = "accounts.google.com";
    // Seen in the popup's address bar: api.practicesoftwaretesting.com/auth/cb/google?...
    private static final String GOOGLE_CALLBACK_PATH = "/auth/cb/google";
    private static final Duration CALLBACK_CLOSE_TIMEOUT = Duration.ofSeconds(5);
    private static final By PAGE_BODY = By.tagName("body");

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

    /**
     * Clicks "Sign in with Google" and returns the URL the popup reaches. We stop at Google's page on
     * purpose: Google blocks sign-in from automated browsers and Google passwords must not be in this
     * repo. The popup is always closed and focus returns to this login page.
     */
    public String openGoogleSignInPopupAndGetUrl() {
        String loginWindow = switchToNewWindowOpenedBy(() -> click(GOOGLE_SIGN_IN_BUTTON));
        try {
            return waitForUrlToReach(GOOGLE_ACCOUNTS_URL);
        } finally {
            closeCurrentWindowAndSwitchTo(loginWindow);
        }
    }

    /**
     * Clicks "Sign in with Google", then waits for a PERSON to sign in to Google in the popup
     * (no Google password is ever typed by code or stored in the repo).
     * Returns the text the popup shows if it stays open on Toolshop's Google callback page
     * (an error such as {"message":"Duplicate Entry"}), or "" if the popup closed itself.
     * The popup is always closed and focus returns to this page.
     */
    public String signInWithGoogleByHand(Duration timeForPerson) {
        String loginWindow = switchToNewWindowOpenedBy(() -> click(GOOGLE_SIGN_IN_BUTTON));
        String popupWindow = driver.getWindowHandle();
        try {
            boolean closed = waitForWindowToCloseOrReach(popupWindow, GOOGLE_CALLBACK_PATH, timeForPerson);
            // On the callback page the popup should hand the login to Toolshop and close itself.
            if (closed || waitForWindowToClose(popupWindow, CALLBACK_CLOSE_TIMEOUT)) {
                return "";
            }
            return driver.findElement(PAGE_BODY).getText().trim();
        } finally {
            if (isWindowOpen(popupWindow)) {
                closeCurrentWindowAndSwitchTo(loginWindow);
            } else {
                driver.switchTo().window(loginWindow);
            }
        }
    }

    /** Follows the "Forgot your Password?" link, which navigates to the next page. */
    public ForgotPasswordPage openForgotPassword() {
        click(FORGOT_PASSWORD_LINK);
        return new ForgotPasswordPage().waitUntilLoaded();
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
