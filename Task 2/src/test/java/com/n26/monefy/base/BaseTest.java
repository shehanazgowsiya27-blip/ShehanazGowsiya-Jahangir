package com.n26.monefy.base;

import com.n26.monefy.driver.DriverManager;
import io.qameta.allure.Allure;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;

/**
 * Base class for all test classes.
 *
 * Responsibilities:
 *  - Lifecycle: start / stop the driver around each test method.
 *  - Screenshot: capture and attach to Allure report on failure.
 *  - Keeping tests independent: full reset between each method (noReset=false).
 */
@Slf4j
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("=== Starting test: {} ===", getClass().getSimpleName());
        DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (!result.isSuccess()) {
            attachScreenshotOnFailure(result.getName());
        }
        DriverManager.quitDriver();
        log.info("=== Finished test: {} — {} ===",
            result.getName(),
            result.isSuccess() ? "PASSED" : "FAILED");
    }

    /**
     * Captures a screenshot and attaches it to the Allure report.
     * Swallowed exceptions ensure cleanup always completes.
     */
    private void attachScreenshotOnFailure(String testName) {
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(
                "Screenshot on failure — " + testName,
                "image/png",
                new ByteArrayInputStream(screenshot),
                "png"
            );
            log.info("Screenshot attached for failed test: {}", testName);
        } catch (Exception e) {
            log.warn("Could not take screenshot after test failure.", e);
        }
    }
}
