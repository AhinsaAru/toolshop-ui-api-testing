package com.ahinsa.toolshop.pages.account;

import com.ahinsa.toolshop.pages.BasePage;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Represents the account profile page (/account/profile). */
public class ProfilePage extends BasePage {
    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By FIRST_NAME = By.cssSelector("[data-test='first-name']");
    private static final By LAST_NAME = By.cssSelector("[data-test='last-name']");
    private static final By EMAIL = By.cssSelector("[data-test='email']");
    // The profile form fields in page order; their labels are read via <label for="...">.
    private static final List<String> PROFILE_FIELDS = List.of(
            "first-name", "last-name", "email", "phone", "street", "postal_code", "city", "state", "country");

    /** Waits for the URL and for the profile data to arrive (the form is empty until the API answers). */
    public ProfilePage() {
        waitForUrlContaining("/account/profile");
        waitUntil(webDriver -> !waitForVisible(FIRST_NAME).getAttribute("value").isEmpty());
    }

    public String getPageTitle() {
        return getText(PAGE_TITLE);
    }

    /** Labels of the profile fields, e.g. ["First name", "Last name", "Email address", ...]. */
    public List<String> getFieldLabels() {
        return PROFILE_FIELDS.stream().map(this::labelOf).toList();
    }

    public String getFirstName() {
        return waitForVisible(FIRST_NAME).getAttribute("value");
    }

    public String getLastName() {
        return waitForVisible(LAST_NAME).getAttribute("value");
    }

    public String getEmail() {
        return waitForVisible(EMAIL).getAttribute("value");
    }

    private String labelOf(String dataTest) {
        WebElement field = waitForVisible(By.cssSelector("[data-test='" + dataTest + "']"));
        return getText(By.cssSelector("label[for='" + field.getAttribute("id") + "']"));
    }
}
