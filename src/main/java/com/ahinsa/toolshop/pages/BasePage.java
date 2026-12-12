package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.driver.DriverFactory;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Provides shared browser interactions and explicit waits for page objects. */
public abstract class BasePage {
    // Waits for elements on a page that is already shown.
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(10);
    // Waits for a new page to render. Measured on the live site: 1.7-6.9 s per fresh load,
    // and occasionally more than 10 s, which made tests fail at random with the shorter wait.
    private static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    // Notifications such as "Product added to shopping cart." (ngx-toastr, shared by every page).
    private static final By TOAST_MESSAGE = By.cssSelector("#toast-container .toast-message");

    protected final WebDriver driver;
    private final WebDriverWait wait;
    private final WebDriverWait pageLoadWait;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        // Angular re-renders elements often; an element replaced mid-check is retried, not a failure.
        this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        this.wait.ignoring(StaleElementReferenceException.class);
        this.pageLoadWait = new WebDriverWait(driver, PAGE_LOAD_TIMEOUT);
        this.pageLoadWait.ignoring(StaleElementReferenceException.class);
    }

    /** Use after driver.get() or a navigation: waits for the element that proves the new page has rendered. */
    protected WebElement waitForPageReady(By locator) {
        return pageLoadWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits for any custom condition; returns its first non-null/true result. */
    protected <T> T waitUntil(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }

    /** A URL change is a navigation, so it gets the page-load timeout. */
    protected void waitForUrlContaining(String fragment) {
        pageLoadWait.until(ExpectedConditions.urlContains(fragment));
    }

    protected void click(By locator) {
        waitForClickable(locator).click();
    }

    protected void enterText(By locator, String text) {
        WebElement element = waitForClickable(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected void waitForPresent(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Counts finished network requests whose URL matches the regex, using the browser's
     * Performance API (works in Chrome and Edge). An entry is recorded only once the response is complete.
     */
    protected long countCompletedRequests(String urlRegex) {
        Object count = ((JavascriptExecutor) driver).executeScript(
                "performance.setResourceTimingBufferSize(1000);"
                        + "const pattern = new RegExp(arguments[0]);"
                        + "return performance.getEntriesByType('resource').filter(e => pattern.test(e.name)).length;",
                urlRegex);
        return ((Number) count).longValue();
    }

    /**
     * Waits until a request matching laterRegex has completed that was STARTED after the most recent
     * request matching earlierRegex. Counting requests is not enough here: a request that began
     * before the action (e.g. the page's own initial load) could finish late and be mistaken for the new one.
     */
    protected void waitForRequestStartedAfter(String earlierRegex, String laterRegex) {
        wait.until(webDriver -> (Boolean) ((JavascriptExecutor) webDriver).executeScript(
                "const entries = performance.getEntriesByType('resource');"
                        + "const earlier = entries.filter(e => new RegExp(arguments[0]).test(e.name));"
                        + "if (earlier.length === 0) { return false; }"
                        + "const start = earlier[earlier.length - 1].startTime;"
                        + "return entries.some(e => new RegExp(arguments[1]).test(e.name) && e.startTime > start);",
                earlierRegex, laterRegex));
    }

    /** Waits until one more matching request has completed than were counted before the action. */
    protected void waitForNewCompletedRequest(String urlRegex, long countBefore) {
        wait.until(webDriver -> countCompletedRequests(urlRegex) > countBefore);
    }

    /**
     * Waits until at least one matching request has completed and no further one completes for 1 s.
     * For pages that fire the same request more than once (the register page's address lookup
     * does), where the last response, not the first, decides the final state.
     */
    protected void waitForRequestsToSettle(String urlRegex) {
        long[] previousCount = {-1};
        new WebDriverWait(driver, PAGE_LOAD_TIMEOUT)
                .pollingEvery(Duration.ofMillis(1000))
                .withMessage("requests matching " + urlRegex + " to complete and settle")
                .until(webDriver -> {
                    long current = countCompletedRequests(urlRegex);
                    boolean settled = current > 0 && current == previousCount[0];
                    previousCount[0] = current;
                    return settled;
                });
    }

    /**
     * Waits until the number of matching elements is the same on two polls 500 ms apart.
     * Needed because the product grid renders cards in steps (e.g. 4 cards, then 9).
     */
    protected List<WebElement> waitForStableList(By locator) {
        int[] previousCount = {-1};
        return new WebDriverWait(driver, WAIT_TIMEOUT)
                .pollingEvery(Duration.ofMillis(500))
                .until(webDriver -> {
                    List<WebElement> current = webDriver.findElements(locator);
                    boolean stable = current.size() == previousCount[0];
                    previousCount[0] = current.size();
                    return stable ? current : null;
                });
    }

    /**
     * Replaces a field's whole value the way a user does (select all, type) and leaves the field
     * with Tab so Angular commits it. clear() is not used: Angular resets an emptied number field to 1.
     */
    protected void replaceValueAndLeaveField(By locator, String value) {
        WebElement field = waitForClickable(locator);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
        field.sendKeys(Keys.TAB);
    }

    /** Empties a field the way a user does (select all, delete) and leaves it so Angular validates it. */
    protected void clearField(By locator) {
        WebElement field = waitForClickable(locator);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(Keys.TAB);
    }

    /**
     * Runs an action and returns the text of the notification (toast) it causes. Toasts that were
     * already on screen are ignored, so an older message can never be mistaken for the new one.
     */
    protected String performAndGetNewToast(Runnable action) {
        List<WebElement> toastsBefore = driver.findElements(TOAST_MESSAGE);
        action.run();
        // A toast follows a server round trip (e.g. create cart, then add item), so it gets the
        // page-load timeout: once the item was added (badge = 1) but the toast came after 10 s.
        // It flies in from transparent; Selenium reports "" for its text until it is visible.
        return new WebDriverWait(driver, PAGE_LOAD_TIMEOUT)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("a new notification (toast) to appear")
                .until(webDriver -> webDriver.findElements(TOAST_MESSAGE).stream()
                .filter(toast -> !toastsBefore.contains(toast))
                .filter(toast -> toast.isDisplayed())
                .map(toast -> toast.getText().trim())
                .filter(text -> !text.isEmpty())
                .findFirst()
                .orElse(null));
    }

    /**
     * Notifications appear in the top-right corner, on top of the header links (e.g. the cart icon),
     * and fade out after a few seconds. Wait for that, as a user would, before clicking underneath.
     */
    protected void waitForNotificationsToDisappear() {
        pageLoadWait.until(ExpectedConditions.invisibilityOfElementLocated(TOAST_MESSAGE));
    }

    /** Waits until an element's text is the same on two polls 300 ms apart (the page has finished re-rendering it). */
    protected String waitForStableText(By locator) {
        String[] previous = {null};
        return new WebDriverWait(driver, WAIT_TIMEOUT)
                .pollingEvery(Duration.ofMillis(300))
                .until(webDriver -> {
                    String current = webDriver.findElement(locator).getText();
                    boolean stable = current.equals(previous[0]);
                    previous[0] = current;
                    return stable ? current : null;
                });
    }

    /**
     * Runs an action that opens a new browser window (popup), switches to that window and returns
     * the handle of the window we came from, so the caller can switch back.
     */
    protected String switchToNewWindowOpenedBy(Runnable action) {
        String originalWindow = driver.getWindowHandle();
        Set<String> windowsBefore = driver.getWindowHandles();
        action.run();
        String newWindow = wait.until(webDriver -> webDriver.getWindowHandles().stream()
                .filter(handle -> !windowsBefore.contains(handle))
                .findFirst()
                .orElse(null));
        driver.switchTo().window(newWindow);
        return originalWindow;
    }

    /** Closes the window that has focus and returns focus to the given window. */
    protected void closeCurrentWindowAndSwitchTo(String windowHandle) {
        driver.close();
        driver.switchTo().window(windowHandle);
    }

    /**
     * Waits (page-load timeout) for the URL of the focused window to contain the fragment and returns
     * the URL. If it never does, returns the last URL instead of throwing, so the test can assert on
     * it and the failure message shows where the browser actually ended up.
     */
    protected String waitForUrlToReach(String fragment) {
        try {
            pageLoadWait.until(ExpectedConditions.urlContains(fragment));
        } catch (TimeoutException e) {
            // Fall through: the caller asserts on the real URL.
        }
        return driver.getCurrentUrl();
    }

    /** True while the window with this handle is still open. */
    protected boolean isWindowOpen(String windowHandle) {
        return driver.getWindowHandles().contains(windowHandle);
    }

    /**
     * Waits until the window has closed or its URL contains the fragment, whichever comes first.
     * Returns true if the window closed. Used for steps a person does by hand (e.g. a Google login),
     * so the caller chooses a long timeout.
     */
    protected boolean waitForWindowToCloseOrReach(String windowHandle, String urlFragment, Duration timeout) {
        new WebDriverWait(driver, timeout)
                .pollingEvery(Duration.ofSeconds(1))
                .withMessage("window to close or reach a URL containing " + urlFragment)
                .until(webDriver -> {
                    if (!isWindowOpen(windowHandle)) {
                        return true;
                    }
                    try {
                        return webDriver.getCurrentUrl().contains(urlFragment);
                    } catch (WebDriverException e) {
                        // While the popup is navigating between sites (Google -> Toolshop) or closing,
                        // the browser may not answer ("did not respond to getCurrentUrl"); poll again.
                        return false;
                    }
                });
        return !isWindowOpen(windowHandle);
    }

    /** Waits up to the timeout for the window to close; returns true if it did. */
    protected boolean waitForWindowToClose(String windowHandle, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(webDriver -> !isWindowOpen(windowHandle));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Like waitForStableText, but for an element that may legitimately be absent: absent counts as "".
     * Returns once two polls 300 ms apart read the same text.
     */
    protected String waitForStableTextOrEmpty(By locator) {
        String[] previous = {null};
        return new WebDriverWait(driver, WAIT_TIMEOUT)
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(StaleElementReferenceException.class)
                .until(webDriver -> {
                    String current = webDriver.findElements(locator).stream()
                            .map(element -> element.getText().trim())
                            .findFirst()
                            .orElse("");
                    boolean stable = current.equals(previous[0]);
                    previous[0] = current;
                    return stable ? current : null;
                });
    }

    /** Checks presence without waiting; use only after the page has settled. */
    protected boolean isDisplayedNow(By locator) {
        return driver.findElements(locator).stream().anyMatch(element -> element.isDisplayed());
    }
}
