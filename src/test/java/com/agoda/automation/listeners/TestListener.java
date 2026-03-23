package com.agoda.automation.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.agoda.automation.factory.DriverFactory;
import com.agoda.automation.utils.LoggerUtils;
import com.agoda.automation.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Thread-safe TestListener with ExtentReports.
 * Uses synchronized initialization and ThreadLocal for test instances.
 * Logs URL, title, and page state on failure for debugging.
 */
public class TestListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private static final Object LOCK = new Object();
    private static boolean initialized = false;

    private static void initExtent() {
        synchronized (LOCK) {
            if (!initialized) {
                ExtentSparkReporter sparkReporter = new ExtentSparkReporter("reports/TestReport.html");
                sparkReporter.config().setDocumentTitle("Agoda Automation Report");
                sparkReporter.config().setReportName("Agoda Test Results");
                sparkReporter.config().setTheme(Theme.STANDARD);

                extent = new ExtentReports();
                extent.attachReporter(sparkReporter);
                extent.setSystemInfo("Application", "Agoda");
                extent.setSystemInfo("Browser", "Chrome");
                extent.setSystemInfo("OS", System.getProperty("os.name"));
                extent.setSystemInfo("Java", System.getProperty("java.version"));

                initialized = true;
                LoggerUtils.info("ExtentReports initialized (thread-safe). Report: reports/TestReport.html");
            }
        }
    }

    @Override
    public void onStart(ITestContext context) {
        initExtent();
        LoggerUtils.info("Test suite started: " + context.getName()
                + " [Thread: " + Thread.currentThread().getId() + "]");
    }

    @Override
    public void onTestStart(ITestResult result) {
        LoggerUtils.info("========== STARTING TEST: " + result.getName()
                + " [Thread: " + Thread.currentThread().getId() + "] ==========");
        synchronized (LOCK) {
            ExtentTest test = extent.createTest(result.getMethod().getMethodName(),
                    result.getMethod().getDescription());
            extentTest.set(test);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        LoggerUtils.info("========== TEST PASSED: " + result.getName()
                + " (" + durationMs + "ms) ==========");
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.PASS, "Test Passed: " + result.getName() + " (" + durationMs + "ms)");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LoggerUtils.error("========== TEST FAILED: " + result.getName() + " ==========");
        LoggerUtils.error("Failure reason: " + result.getThrowable().getMessage());

        // Enhanced failure logging — log URL, title, and page state
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                String currentUrl = driver.getCurrentUrl();
                String pageTitle = driver.getTitle();
                LoggerUtils.error("Failure URL: " + currentUrl);
                LoggerUtils.error("Failure Page Title: " + pageTitle);
                LoggerUtils.error("Failure Thread: " + Thread.currentThread().getId());
            } catch (Exception e) {
                LoggerUtils.error("Could not capture page state: " + e.getMessage());
            }

            // Capture screenshot
            String screenshotPath = ScreenshotUtils.captureScreenshot(driver, result.getName());
            LoggerUtils.info("Failure screenshot saved at: " + screenshotPath);

            ExtentTest test = extentTest.get();
            if (test != null) {
                test.log(Status.FAIL, "Test Failed: " + result.getThrowable().getMessage());
                test.log(Status.INFO, "Screenshot: " + screenshotPath);
                try {
                    test.log(Status.INFO, "URL: " + driver.getCurrentUrl());
                    test.log(Status.INFO, "Title: " + driver.getTitle());
                } catch (Exception ignored) {
                }
            }
        } else {
            ExtentTest test = extentTest.get();
            if (test != null) {
                test.log(Status.FAIL, "Test Failed: " + result.getThrowable().getMessage());
                test.log(Status.WARNING, "Driver was null — no screenshot or page state captured");
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LoggerUtils.warn("========== TEST SKIPPED: " + result.getName() + " ==========");
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.SKIP, "Test Skipped: " + result.getName());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        LoggerUtils.info("Test suite finished: " + context.getName()
                + " [Thread: " + Thread.currentThread().getId() + "]");
        synchronized (LOCK) {
            if (extent != null) {
                extent.flush();
                LoggerUtils.info("ExtentReports flushed. HTML report generated at: reports/TestReport.html");
            }
        }
    }
}
