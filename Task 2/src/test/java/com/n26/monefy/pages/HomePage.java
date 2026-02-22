package com.n26.monefy.pages;

import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Page Object for the Monefy home screen.
 *
 * The home screen is the core UI: a circular budget wheel surrounded by
 * category icons, with a balance summary in the centre and Income/Expense
 * action buttons on the left and right.
 */
@Slf4j
public class HomePage extends BasePage {

    // -- Balance --
    public static final By BALANCE_AMOUNT =
        By.id("com.monefy.app.lite:id/balance_amount");
    private static final By INCOME_AMOUNT =
        By.id("com.monefy.app.lite:id/income_amount_text");
    private static final By EXPENSE_AMOUNT =
        By.id("com.monefy.app.lite:id/expense_amount_text");

    // -- Primary action buttons --
    private static final By ADD_INCOME_BUTTON =
        By.id("com.monefy.app.lite:id/income_button");
    private static final By ADD_EXPENSE_BUTTON =
        By.id("com.monefy.app.lite:id/expense_button");

    // -- Expense category spokes on the wheel --
    private static final By CATEGORY_FOOD =
        By.xpath("//android.widget.ImageView[@content-desc='Food']");
    private static final By CATEGORY_TRANSPORT =
        By.xpath("//android.widget.ImageView[@content-desc='Transportation']");
    private static final By CATEGORY_ENTERTAINMENT =
        By.xpath("//android.widget.ImageView[@content-desc='Entertainment']");
    private static final By CATEGORY_SALARY =
        By.xpath("//android.widget.ImageView[@content-desc='Salary']");
    private static final By CATEGORY_DEPOSITS =
        By.xpath("//android.widget.ImageView[@content-desc='Deposits']");

    // -- Navigation / top bar --
    private static final By LEFT_MENU_BUTTON =
        By.id("com.monefy.app.lite:id/leftNavigationButton");
    private static final By PERIOD_TITLE =
        By.id("com.monefy.app.lite:id/choosePeriodTextView");

    // -- Menu options (after opening left drawer) --
    private static final By TRANSFER_MENU_ITEM =
        By.xpath("//android.widget.TextView[@text='Transfer']");

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    @Step("Read displayed balance from home screen")
    public String getDisplayedBalance() {
        String balance = getText(BALANCE_AMOUNT);
        log.info("Home screen balance: {}", balance);
        return balance;
    }

    @Step("Read total income amount from home screen")
    public String getIncomeAmount() {
        return getText(INCOME_AMOUNT);
    }

    @Step("Read total expense amount from home screen")
    public String getExpenseAmount() {
        return getText(EXPENSE_AMOUNT);
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    @Step("Tap 'Add Income' button (+)")
    public AddTransactionPage tapAddIncome() {
        tap(ADD_INCOME_BUTTON);
        return new AddTransactionPage();
    }

    @Step("Tap expense category: Food")
    public AddTransactionPage tapFoodCategory() {
        tap(CATEGORY_FOOD);
        return new AddTransactionPage();
    }

    @Step("Tap expense category: Transportation")
    public AddTransactionPage tapTransportationCategory() {
        tap(CATEGORY_TRANSPORT);
        return new AddTransactionPage();
    }

    @Step("Tap expense category: Entertainment")
    public AddTransactionPage tapEntertainmentCategory() {
        tap(CATEGORY_ENTERTAINMENT);
        return new AddTransactionPage();
    }

    @Step("Open left navigation menu")
    public HomePage openMenu() {
        tap(LEFT_MENU_BUTTON);
        return this;
    }

    @Step("Navigate to Transfer screen via menu")
    public TransferPage navigateToTransfer() {
        openMenu();
        tap(TRANSFER_MENU_ITEM);
        return new TransferPage();
    }

    @Step("Verify home screen is displayed")
    public boolean isDisplayed() {
        return isElementDisplayed(BALANCE_AMOUNT);
    }
}
