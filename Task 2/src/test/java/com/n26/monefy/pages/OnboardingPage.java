package com.n26.monefy.pages;

import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Page Object for the Monefy onboarding/first-launch screens.
 *
 * Monefy shows an onboarding carousel on first install. Tests need to
 * dismiss it before interacting with actual app functionality.
 */
@Slf4j
public class OnboardingPage extends BasePage {

    // Onboarding elements
    private static final By GET_STARTED_BUTTON =
        By.id("com.monefy.app.lite:id/buttonStart");
    private static final By CLOSE_BUTTON =
        By.xpath("//android.widget.ImageButton[@content-desc='Close']");
    private static final By DISMISS_PROMO_BUTTON =
        By.id("com.monefy.app.lite:id/buttonClose");

    /**
     * Dismisses all onboarding and promo overlay screens if present.
     * Safe to call even if the app skips onboarding (e.g., noReset=true).
     */
    @Step("Dismiss onboarding screens")
    public HomePage dismissOnboarding() {
        log.info("Checking for onboarding screens...");

        if (isElementDisplayed(GET_STARTED_BUTTON)) {
            tap(GET_STARTED_BUTTON);
            log.info("Dismissed 'Get Started' screen.");
        }

        if (isElementDisplayed(DISMISS_PROMO_BUTTON)) {
            tap(DISMISS_PROMO_BUTTON);
            log.info("Dismissed promo overlay.");
        }

        if (isElementDisplayed(CLOSE_BUTTON)) {
            tap(CLOSE_BUTTON);
            log.info("Dismissed close button overlay.");
        }

        return new HomePage();
    }
}
