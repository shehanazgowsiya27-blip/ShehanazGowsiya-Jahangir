package com.n26.monefy.tests;

import com.n26.monefy.base.BaseTest;
import com.n26.monefy.pages.HomePage;
import com.n26.monefy.pages.OnboardingPage;
import com.n26.monefy.utils.CurrencyParser;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Flow 2 — Add Income and Verify Balance Increase
 *
 * Why this flow is critical:
 * Income entry is the counterpart to expense recording. The net balance
 * (income − expenses) is the core metric users rely on to track their
 * financial health. A wrong balance after income breaks user trust as
 * severely as a wrong expense calculation.
 */
@Epic("Monefy Core Flows")
@Feature("Income Recording")
public class AddIncomeTest extends BaseTest {

    @Test(description = "Adding a salary income increases the balance by the correct amount")
    @Story("User records a salary income")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN the app is freshly launched with zero balance
        WHEN the user taps the Income (+) button and enters 1500
        THEN the balance on the home screen increases by 1500
        AND the income amount field shows 1500
        """)
    public void addSalaryIncomeUpdatesBalance() {
        // Arrange
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        double balanceBefore = CurrencyParser.parse(homePage.getDisplayedBalance());

        // Act
        homePage
            .tapAddIncome()
            .enterAmount("1500")
            .confirm();

        // Assert
        double balanceAfter  = CurrencyParser.parse(homePage.getDisplayedBalance());
        double incomeDisplayed = CurrencyParser.parse(homePage.getIncomeAmount());

        assertThat(balanceAfter)
            .as("Balance should increase by 1500 after adding $1500 income")
            .isEqualTo(balanceBefore + 1500.0, org.assertj.core.data.Offset.offset(0.01));

        assertThat(incomeDisplayed)
            .as("Income summary should reflect $1500")
            .isEqualTo(1500.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(description = "Net balance reflects income minus expenses accurately")
    @Story("User checks net balance after income and expenses")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN the user records $2000 income and $750 in expenses
        WHEN they view the home screen
        THEN the balance shows $1250
        AND income total shows $2000
        AND expense total shows $750
        """)
    public void netBalanceReflectsIncomeMinusExpenses() {
        // Arrange & Act
        HomePage homePage = new OnboardingPage().dismissOnboarding();

        // Record income
        homePage.tapAddIncome().enterAmount("2000").confirm();

        // Record expenses
        homePage.tapFoodCategory().enterAmount("500").confirm();
        homePage.tapTransportationCategory().enterAmount("250").confirm();

        // Assert
        double balance = CurrencyParser.parse(homePage.getDisplayedBalance());
        double income  = CurrencyParser.parse(homePage.getIncomeAmount());
        double expense = CurrencyParser.parse(homePage.getExpenseAmount());

        assertThat(balance)
            .as("Net balance should be 2000 - 750 = 1250")
            .isEqualTo(1250.0, org.assertj.core.data.Offset.offset(0.01));

        assertThat(income)
            .as("Income total should be 2000")
            .isEqualTo(2000.0, org.assertj.core.data.Offset.offset(0.01));

        assertThat(expense)
            .as("Expense total should be 750")
            .isEqualTo(750.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(description = "Multiple income entries accumulate correctly")
    @Story("User records multiple income sources")
    @Severity(SeverityLevel.NORMAL)
    @Description("""
        GIVEN the user records 3 income entries: 1000, 500, 250
        WHEN they view the home screen
        THEN the balance shows 1750
        """)
    public void multipleIncomeEntriesAccumulate() {
        // Arrange
        HomePage homePage = new OnboardingPage().dismissOnboarding();

        // Act
        homePage.tapAddIncome().enterAmount("1000").confirm();
        homePage.tapAddIncome().enterAmount("500").confirm();
        homePage.tapAddIncome().enterAmount("250").confirm();

        // Assert
        double balance = CurrencyParser.parse(homePage.getDisplayedBalance());
        assertThat(balance)
            .as("Three income entries (1000 + 500 + 250) should total $1750")
            .isEqualTo(1750.0, org.assertj.core.data.Offset.offset(0.01));
    }
}
