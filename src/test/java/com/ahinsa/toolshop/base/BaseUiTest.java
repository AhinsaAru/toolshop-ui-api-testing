package com.ahinsa.toolshop.base;

import com.ahinsa.toolshop.api.clients.UsersClient;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.User;
import com.ahinsa.toolshop.driver.BrowserType;
import com.ahinsa.toolshop.driver.DriverFactory;
import io.restassured.response.Response;
import java.util.Locale;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/** Provides shared setup for UI tests. */
public abstract class BaseUiTest {
    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("") String browser) {
        ConfigReader config = new ConfigReader();
        String configuredBrowser = browser;
        if (configuredBrowser == null || configuredBrowser.isBlank()) {
            configuredBrowser = config.getRequiredProperty("browser");
        }
        // Off by default; CI sets HEADLESS=true (or run locally with -Dheadless=true).
        boolean headless = Boolean.parseBoolean(config.getProperty("headless", "false"));

        BrowserType browserType = switch (configuredBrowser.trim().toLowerCase(Locale.ROOT)) {
            case "chrome" -> BrowserType.CHROME;
            case "edge" -> BrowserType.EDGE;
            default -> throw new IllegalArgumentException(
                    "Unsupported browser configuration: " + configuredBrowser);
        };
        DriverFactory.createDriver(browserType, headless);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /**
     * Hybrid setup: creates a fresh account through the API (fast) for a test that then works in the UI.
     * Never use the shared demo accounts for this: wrong-password tests locked one of them.
     * This is setup, not the behaviour under test, so it fails fast with the API's answer.
     */
    protected User registerThrowawayCustomer() {
        User user = TestDataFactory.newCustomer();
        Response response = new UsersClient().register(user);
        Assert.assertEquals(response.statusCode(), 201,
                "Setup failed: could not register throwaway account " + user.email() + ". API said: " + response.asString());
        return user;
    }
}
