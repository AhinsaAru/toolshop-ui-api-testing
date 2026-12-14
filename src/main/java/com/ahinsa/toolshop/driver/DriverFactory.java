package com.ahinsa.toolshop.driver;

import java.util.logging.Level;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/** Owns browser driver creation and cleanup. */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    // Headless browsers default to a small 800x600 window; a desktop size keeps the same layout as locally.
    private static final String WINDOW_SIZE = "--window-size=1920,1080";

    /**
     * Creates the browser for this thread. Headless mode is for CI runners, which have no screen;
     * locally the browser stays visible so a failing test can be watched.
     */
    public static WebDriver createDriver(BrowserType browserType, boolean headless) {
        if (browserType == null) {
            throw new IllegalArgumentException("Browser type must not be null.");
        }
        if (DRIVER.get() != null) {
            throw new IllegalStateException("A WebDriver is already active on this thread.");
        }

        // Keep browser console warnings/errors so a failing test can report them (see BrowserDiagnostics).
        LoggingPreferences logging = new LoggingPreferences();
        logging.enable(LogType.BROWSER, Level.WARNING);

        WebDriver driver = switch (browserType) {
            case CHROME -> {
                ChromeOptions options = new ChromeOptions();
                options.setCapability("goog:loggingPrefs", logging);
                if (headless) {
                    options.addArguments("--headless=new", WINDOW_SIZE);
                }
                yield new ChromeDriver(options);
            }
            case EDGE -> {
                EdgeOptions options = new EdgeOptions();
                options.setCapability("ms:loggingPrefs", logging);
                if (headless) {
                    options.addArguments("--headless=new", WINDOW_SIZE);
                }
                yield new EdgeDriver(options);
            }
        };
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver has been created on this thread.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
