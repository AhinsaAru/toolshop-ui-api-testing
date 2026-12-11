package com.ahinsa.toolshop.base;

import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.driver.BrowserType;
import com.ahinsa.toolshop.driver.DriverFactory;
import java.util.Locale;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/** Provides shared setup for UI tests. */
public abstract class BaseUiTest {
    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("") String browser) {
        String configuredBrowser = browser;
        if (configuredBrowser == null || configuredBrowser.isBlank()) {
            configuredBrowser = new ConfigReader().getRequiredProperty("browser");
        }

        BrowserType browserType = switch (configuredBrowser.trim().toLowerCase(Locale.ROOT)) {
            case "chrome" -> BrowserType.CHROME;
            case "edge" -> BrowserType.EDGE;
            default -> throw new IllegalArgumentException(
                    "Unsupported browser configuration: " + configuredBrowser);
        };
        DriverFactory.createDriver(browserType);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
