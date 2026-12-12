package com.ahinsa.toolshop.listeners;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.driver.DriverFactory;
import com.ahinsa.toolshop.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.ahinsa.toolshop.utils.BrowserDiagnostics;
import java.util.List;
import org.openqa.selenium.WebDriver;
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
        String testName = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
        // Data-driven rows get their own label (LoginData.toString), e.g. "[LOGIN-004: Email empty]".
        if (result.getParameters().length > 0) {
            testName += " " + java.util.Arrays.toString(result.getParameters());
        }
        CURRENT_TEST.set(extentReports.createTest(testName, result.getMethod().getDescription()));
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
            attachBrowserDiagnostics(test, result.getName());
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

    /** Adds console errors and failed API calls to the report, and prints them for CI logs. */
    private void attachBrowserDiagnostics(ExtentTest test, String testName) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            List<String> failedRequests = BrowserDiagnostics.failedRequests(driver);
            List<String> consoleErrors = BrowserDiagnostics.consoleErrors(driver);
            String diagnostics = "Failed requests (HTTP 400+): " + (failedRequests.isEmpty() ? "none" : failedRequests)
                    + "\nBrowser console (warnings/errors): " + (consoleErrors.isEmpty() ? "none" : consoleErrors);
            test.info(MarkupHelper.createCodeBlock(diagnostics));
            System.out.println("[DIAGNOSTICS] " + testName + "\n" + diagnostics);
        } catch (WebDriverException | IllegalStateException exception) {
            test.warning("Unable to collect browser diagnostics: " + exception.getMessage());
        }
    }

    private ExtentTest currentTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is active on this thread.");
        }
        return test;
    }
}
