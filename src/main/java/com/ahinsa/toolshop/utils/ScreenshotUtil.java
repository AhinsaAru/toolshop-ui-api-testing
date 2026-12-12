package com.ahinsa.toolshop.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Provides screenshot utilities for UI tests. */
public final class ScreenshotUtil {
    private static final Path SCREENSHOT_DIRECTORY = Path.of("screenshots");
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtil() {
    }

    public static Path capture(WebDriver driver, String testName) throws IOException {
        Objects.requireNonNull(driver, "WebDriver must not be null.");
        if (testName == null || testName.isBlank()) {
            throw new IllegalArgumentException("Test name must not be blank.");
        }

        Files.createDirectories(SCREENSHOT_DIRECTORY);
        String safeTestName = testName.replaceAll("[^A-Za-z0-9._-]", "_");
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        Path screenshotPath = SCREENSHOT_DIRECTORY.resolve(safeTestName + "-" + timestamp + ".png");
        byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        return Files.write(screenshotPath, screenshot);
    }
}
