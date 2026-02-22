package com.n26.monefy.pages;

import com.n26.monefy.config.AppConfig;
import com.n26.monefy.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.aeonbits.owner.ConfigFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base page providing shared driver access and common wait/interaction helpers.
 *
 * All page objects extend this class, keeping low-level Selenium/Appium calls
 * in a single place. Tests never interact with the driver directly.
 */
@Slf4j
public abstract class BasePage {

    private static final AppConfig CONFIG = ConfigFactory.create(AppConfig.class);

    protected AndroidDriver driver() {
        return DriverManager.getDriver();
    }

    protected WebDriverWait getWait() {
        return new WebDriverWait(driver(), Duration.ofSeconds(CONFIG.explicitWaitSeconds()));
    }

    protected WebElement waitForVisible(By locator) {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            List<WebElement> elements = driver().findElements(locator);
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Tap element: {locator}")
    protected void tap(By locator) {
        waitForClickable(locator).click();
        log.debug("Tapped element: {}", locator);
    }

    @Step("Enter text '{text}' into element: {locator}")
    protected void enterText(By locator, String text) {
        WebElement el = waitForClickable(locator);
        el.clear();
        el.sendKeys(text);
        log.debug("Entered text '{}' into {}", text, locator);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }
}
