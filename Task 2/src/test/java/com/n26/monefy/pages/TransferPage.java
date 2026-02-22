package com.n26.monefy.pages;

import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Page Object for the Transfer screen.
 *
 * A transfer moves money between two accounts (e.g., Cash → Payment Card)
 * without affecting the total net balance. This page covers the amount entry
 * and account selection within the transfer flow.
 */
@Slf4j
public class TransferPage extends BasePage {

    // -- Amount input on transfer screen (reuses same keyboard IDs) --
    private static final By KEY_0 = By.id("com.monefy.app.lite:id/buttonKeyboard0");
    private static final By KEY_1 = By.id("com.monefy.app.lite:id/buttonKeyboard1");
    private static final By KEY_2 = By.id("com.monefy.app.lite:id/buttonKeyboard2");
    private static final By KEY_3 = By.id("com.monefy.app.lite:id/buttonKeyboard3");
    private static final By KEY_4 = By.id("com.monefy.app.lite:id/buttonKeyboard4");
    private static final By KEY_5 = By.id("com.monefy.app.lite:id/buttonKeyboard5");
    private static final By KEY_6 = By.id("com.monefy.app.lite:id/buttonKeyboard6");
    private static final By KEY_7 = By.id("com.monefy.app.lite:id/buttonKeyboard7");
    private static final By KEY_8 = By.id("com.monefy.app.lite:id/buttonKeyboard8");
    private static final By KEY_9 = By.id("com.monefy.app.lite:id/buttonKeyboard9");

    private static final By KEY_CONFIRM =
        By.id("com.monefy.app.lite:id/buttonKeyboardOk");

    // -- Account selectors --
    private static final By SENDER_ACCOUNT_DROPDOWN =
        By.id("com.monefy.app.lite:id/transfer_from_account_spinner");
    private static final By RECEIVER_ACCOUNT_DROPDOWN =
        By.id("com.monefy.app.lite:id/transfer_to_account_spinner");

    // -- Account options (inside spinner) --
    private static final By ACCOUNT_CASH =
        By.xpath("//android.widget.TextView[@text='Cash']");
    private static final By ACCOUNT_PAYMENT_CARD =
        By.xpath("//android.widget.TextView[@text='Payment card']");

    // -- Amount display --
    private static final By AMOUNT_DISPLAY =
        By.id("com.monefy.app.lite:id/textViewKeyboardValue");

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    @Step("Enter transfer amount: {amount}")
    public TransferPage enterAmount(String amount) {
        for (char c : amount.toCharArray()) {
            tap(digitKey(c));
        }
        log.info("Entered transfer amount: {}", amount);
        return this;
    }

    @Step("Select sender account: Cash")
    public TransferPage selectSenderCash() {
        tap(SENDER_ACCOUNT_DROPDOWN);
        tap(ACCOUNT_CASH);
        return this;
    }

    @Step("Select receiver account: Payment Card")
    public TransferPage selectReceiverPaymentCard() {
        tap(RECEIVER_ACCOUNT_DROPDOWN);
        tap(ACCOUNT_PAYMENT_CARD);
        return this;
    }

    @Step("Confirm transfer")
    public HomePage confirmTransfer() {
        tap(KEY_CONFIRM);
        log.info("Transfer confirmed.");
        return new HomePage();
    }

    @Step("Read displayed transfer amount")
    public String getDisplayedAmount() {
        return getText(AMOUNT_DISPLAY);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private By digitKey(char digit) {
        return switch (digit) {
            case '0' -> KEY_0;
            case '1' -> KEY_1;
            case '2' -> KEY_2;
            case '3' -> KEY_3;
            case '4' -> KEY_4;
            case '5' -> KEY_5;
            case '6' -> KEY_6;
            case '7' -> KEY_7;
            case '8' -> KEY_8;
            case '9' -> KEY_9;
            default  -> throw new IllegalArgumentException(
                "Unsupported character in transfer amount: '" + digit + "'");
        };
    }
}
