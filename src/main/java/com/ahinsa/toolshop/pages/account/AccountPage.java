package com.ahinsa.toolshop.pages.account;

import com.ahinsa.toolshop.pages.BasePage;
import com.ahinsa.toolshop.pages.components.HeaderComponent;
import org.openqa.selenium.By;

/** Represents the signed-in account overview page (/account). */
public class AccountPage extends BasePage {
    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");

    /** Waits until the browser has actually navigated to the account area. */
    public AccountPage() {
        waitForUrlContaining("/account");
    }

    public String getPageTitle() {
        return getText(PAGE_TITLE);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
