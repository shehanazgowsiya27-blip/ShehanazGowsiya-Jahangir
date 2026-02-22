package com.n26.monefy.tests;

import com.n26.monefy.base.BaseTest;
import com.n26.monefy.pages.HomePage;
import com.n26.monefy.pages.OnboardingPage;
import com.n26.monefy.utils.CurrencyParser;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Flow 3 — Transfer Between Accounts and Verify Balance Integrity
 *
 * Why this flow is critical:
 * A transfer is an internal movement of money — it must not inflate or
 * deflate the net balance. BUG-002 discovered during exploratory testing
 * showed that "All Accounts" could show an inflated figure after transfers.
 * These tests act as a regression guard for that specific class of defect,
 * making this one of the highest-value checks in the suite.
 */
@Epic("Monefy Core Flows")
@Feature("Account Transfer")
public class TransferTest extends BaseTest {

    @Test(description = "Transferring between accounts does not change the net total balance")
    @Story("User transfers money from Cash to Payment Card")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN the user has $500 income distributed across accounts
        WHEN they transfer $100 from Cash to Payment Card
        THEN the total net balance (All Accounts view) remains unchanged at $500
        This is a direct regression test for BUG-002 found during exploratory testing.
        """)
    public void transferDoesNotChangeNetTotalBalance() {
        // Arrange — seed initial balance
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        homePage.tapAddIncome().enterAmount("500").confirm();
        double totalBalanceBefore = CurrencyParser.parse(homePage.getDisplayedBalance());

        // Act — transfer $100 from Cash → Payment Card
        homePage.navigateToTransfer()
                .enterAmount("100")
                .selectSenderCash()
                .selectReceiverPaymentCard()
                .confirmTransfer();

        // Assert — net total must be unchanged
        double totalBalanceAfter = CurrencyParser.parse(homePage.getDisplayedBalance());

        assertThat(totalBalanceAfter)
            .as("Net total balance should be unchanged after an internal transfer. " +
                "A change indicates double-counting — see BUG-002.")
            .isEqualTo(totalBalanceBefore, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(description = "Transfer amount is correctly reflected across multiple transfers")
    @Story("User makes multiple transfers and verifies cumulative balance")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN the user has $1000 income
        WHEN they perform two transfers: $300 and $200
        THEN the net total balance after both transfers is still $1000
        """)
    public void multipleTransfersPreserveNetBalance() {
        // Arrange
        HomePage homePage = new OnboardingPage().dismissOnboarding();
        homePage.tapAddIncome().enterAmount("1000").confirm();
        double expectedBalance = CurrencyParser.parse(homePage.getDisplayedBalance());

        // Act — two separate transfers
        homePage.navigateToTransfer()
                .enterAmount("300")
                .selectSenderCash()
                .selectReceiverPaymentCard()
                .confirmTransfer();

        homePage.navigateToTransfer()
                .enterAmount("200")
                .selectSenderCash()
                .selectReceiverPaymentCard()
                .confirmTransfer();

        // Assert
        double finalBalance = CurrencyParser.parse(homePage.getDisplayedBalance());

        assertThat(finalBalance)
            .as("After two internal transfers, total balance should remain $1000")
            .isEqualTo(expectedBalance, org.assertj.core.data.Offset.offset(0.01));
    }
}
