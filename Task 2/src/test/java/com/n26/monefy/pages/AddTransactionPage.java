package com.n26.monefy.pages;

import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Page Object for the transaction entry screen (income & expense).
 *
 * Monefy uses the same calculator UI for both income and expense entry.
 * After opening via a category tap, the user types an amount and confirms.
 *
 * Calculator layout:
 *  [7][8][9][÷]
 *  [4][5][6][×]
 *  [1][2][3][−]
 *  [.][0][✓][+]
 */
@Slf4j
public class AddTransactionPage extends BasePage {

    // -- Calculator digit keys --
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
    private static final By KEY_DOT = By.id("com.monefy.app.lite:id/buttonKeyboardDot");

    // -- Operator keys --
    private static final By KEY_PLUS  = By.id("com.monefy.app.lite:id/buttonKeyboardPlus");
    private static final By KEY_MINUS = By.id("com.monefy.app.lite:id/buttonKeyboardMinus");

    // -- Action keys --
    private static final By KEY_CONFIRM = By.id("com.monefy.app.lite:id/buttonKeyboardOk");

    // -- Amount display --
    private static final By AMOUNT_DISPLAY =
        By.id("com.monefy.app.lite:id/textViewKeyboardValue");

    // -- Note field (optional) --
    private static final By NOTE_FIELD =
        By.id("com.monefy.app.lite:id/textViewNote");

    // -------------------------------------------------------------------------
    // Amount entry
    // -------------------------------------------------------------------------

    /**
     * Enters an amount by tapping individual digit keys.
     * Supports decimal notation (e.g., "12.50").
     *
     * @param amount String representation, e.g. "50", "12.50"
     */
    @Step("Enter amount: {amount}")
    public AddTransactionPage enterAmount(String amount) {
        for (char c : amount.toCharArray()) {
            tapDigit(c);
        }
        log.info("Entered amount: {}", amount);
        return this;
    }

    @Step("Add note: {note}")
    public AddTransactionPage addNote(String note) {
        enterText(NOTE_FIELD, note);
        return this;
    }

    @Step("Confirm transaction entry")
    public HomePage confirm() {
        tap(KEY_CONFIRM);
        log.info("Transaction confirmed.");
        return new HomePage();
    }

    @Step("Read displayed amount from calculator")
    public String getDisplayedAmount() {
        return getText(AMOUNT_DISPLAY);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void tapDigit(char digit) {
        By key = switch (digit) {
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
            case '.' -> KEY_DOT;
            case '+' -> KEY_PLUS;
            case '-' -> KEY_MINUS;
            default  -> throw new IllegalArgumentException(
                "Unsupported character in amount: '" + digit + "'");
        };
        tap(key);
    }
}
