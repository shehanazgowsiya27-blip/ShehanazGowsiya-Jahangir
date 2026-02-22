package com.n26.monefy.tests;

import com.n26.monefy.base.BaseTest;
import com.n26.monefy.pages.HomePage;
import com.n26.monefy.pages.OnboardingPage;
import com.n26.monefy.utils.CurrencyParser;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Flow 1 — Add an Expense and Verify Balance Deduction
 *
 * Why this flow is critical:
 * Recording expenses is the #1 use case of Monefy. If the balance
 * does not update correctly after an expense, the entire app's value
 * proposition is broken. This is the highest-priority regression check.
 */
@Epic("Monefy Core Flows")
@Feature("Expense Recording")
public class AddExpenseTest extends BaseTest {

    @Test(description = "Adding a food expense deducts the correct amount from the balance")
    @Story("User records a food expense")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN the app is freshly launched with zero balance
        WHEN the user taps the Food category and enters 50
        THEN the balance displayed on the home screen decreases by 50
        AND the expense amount field shows 50
        """)
    public void addFoodExpenseUpdatesBalance() {
        // Arrange
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        double balanceBefore = CurrencyParser.parse(homePage.getDisplayedBalance());

        // Act
        homePage
            .tapFoodCategory()
            .enterAmount("50")
            .confirm();

        // Assert
        double balanceAfter = CurrencyParser.parse(homePage.getDisplayedBalance());
        double expenseAmount = CurrencyParser.parse(homePage.getExpenseAmount());

        assertThat(balanceAfter)
            .as("Balance should decrease by 50 after recording a $50 food expense")
            .isEqualTo(balanceBefore - 50.0, org.assertj.core.data.Offset.offset(0.01));

        assertThat(expenseAmount)
            .as("Expense summary should reflect $50")
            .isEqualTo(50.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(description = "Adding a transport expense deducts the correct amount from existing balance")
    @Story("User records a transportation expense")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN the app has a pre-existing balance
        WHEN the user records a $25 transportation expense
        THEN the balance decreases by exactly $25
        """)
    public void addTransportExpenseDeductsFromBalance() {
        // Arrange: seed income first to have a non-zero balance
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        homePage
            .tapAddIncome()
            .enterAmount("200")
            .confirm();
        double balanceAfterIncome = CurrencyParser.parse(homePage.getDisplayedBalance());

        // Act
        homePage
            .tapTransportationCategory()
            .enterAmount("25")
            .confirm();

        // Assert
        double balanceAfterExpense = CurrencyParser.parse(homePage.getDisplayedBalance());

        assertThat(balanceAfterExpense)
            .as("Balance after transport expense should be income - 25")
            .isEqualTo(balanceAfterIncome - 25.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(description = "Multiple sequential expenses accumulate correctly in the balance")
    @Story("User records multiple expenses in one session")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN the app has a $300 income
        WHEN the user records 3 separate expenses (50 + 30 + 20 = 100)
        THEN the final balance is $200
        """)
    public void multipleExpensesAccumulateCorrectly() {
        // Arrange
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        homePage
            .tapAddIncome()
            .enterAmount("300")
            .confirm();

        // Act
        homePage.tapFoodCategory().enterAmount("50").confirm();
        homePage.tapTransportationCategory().enterAmount("30").confirm();
        homePage.tapEntertainmentCategory().enterAmount("20").confirm();

        // Assert
        double finalBalance = CurrencyParser.parse(homePage.getDisplayedBalance());
        assertThat(finalBalance)
            .as("After $300 income and $100 total expenses, balance should be $200")
            .isEqualTo(200.0, org.assertj.core.data.Offset.offset(0.01));
    }
}
