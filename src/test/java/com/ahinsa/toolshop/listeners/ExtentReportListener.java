package com.ahinsa.toolshop.listeners;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.driver.DriverFactory;
import com.ahinsa.toolshop.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.WebDriverException;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Provides TestNG reporting and failure evidence. */
public final class ExtentReportListener implements ITestListener, ISuiteListener {
    private static final Path REPORT_DIRECTORY = Path.of("ExtentReports");
    private static final Path REPORT_FILE = REPORT_DIRECTORY.resolve("TestReport.html");
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private final ExtentReports extentReports = new ExtentReports();

    @Override
    public void onStart(ISuite suite) {
        try {
            Files.createDirectories(REPORT_DIRECTORY);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create report directory: " + REPORT_DIRECTORY, exception);
        }
        extentReports.attachReporter(new ExtentSparkReporter(REPORT_FILE.toString()));
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getTestClass().getName() + "." + result.getName();
        CURRENT_TEST.set(extentReports.createTest(testName));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        currentTest().pass("Test passed.");
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = currentTest();
        test.fail(result.getThrowable());

        if (BaseUiTest.class.isAssignableFrom(result.getTestClass().getRealClass())) {
            try {
                Path screenshot = ScreenshotUtil.capture(DriverFactory.getDriver(), result.getName());
                // Relative to the report folder so the image still loads after the report is moved or downloaded from CI.
                String relativePath = REPORT_DIRECTORY.toAbsolutePath()
                        .relativize(screenshot.toAbsolutePath())
                        .toString()
                        .replace('\\', '/');
                test.addScreenCaptureFromPath(relativePath);
            } catch (IOException | WebDriverException exception) {
                test.warning("Unable to capture failure screenshot: " + exception.getMessage());
            }
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Throwable cause = result.getThrowable();
        currentTest().skip(cause == null ? "Test skipped." : cause.toString());
        CURRENT_TEST.remove();
    }

    @Override
    public void onFinish(ISuite suite) {
        extentReports.flush();
    }

    private ExtentTest currentTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is active on this thread.");
        }
        return test;
    }
}
