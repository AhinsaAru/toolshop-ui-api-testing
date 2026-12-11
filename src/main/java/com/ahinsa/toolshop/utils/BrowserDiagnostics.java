package com.ahinsa.toolshop.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

/**
 * Collects evidence from the browser when a UI test fails: console errors and API calls that
 * returned an error status. A screenshot shows WHAT went wrong; this shows WHY (e.g. a 429 or 500).
 */
public final class BrowserDiagnostics {

    private BrowserDiagnostics() {
    }

    /** Browser console messages at WARNING level or above (needs the logging preference set in DriverFactory). */
    public static List<String> consoleErrors(WebDriver driver) {
        List<String> messages = new ArrayList<>();
        try {
            for (LogEntry entry : driver.manage().logs().get(LogType.BROWSER)) {
                if (entry.getLevel().intValue() >= Level.WARNING.intValue()) {
                    messages.add(entry.getLevel() + " " + entry.getMessage());
                }
            }
        } catch (WebDriverException | UnsupportedOperationException exception) {
            messages.add("Console log not available in this browser: " + exception.getClass().getSimpleName());
        }
        return messages;
    }

    /** Network requests that finished with HTTP 400+, read from the Performance API (Chrome and Edge). */
    @SuppressWarnings("unchecked")
    public static List<String> failedRequests(WebDriver driver) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return performance.getEntriesByType('resource')"
                        + ".filter(e => e.responseStatus >= 400)"
                        + ".map(e => e.responseStatus + ' ' + e.name);");
        return result instanceof List<?> list ? (List<String>) list : List.of();
    }
}
