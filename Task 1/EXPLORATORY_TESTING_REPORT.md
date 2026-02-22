# Exploratory Testing Session — Monefy Money Manager (Android)

**Tester:** Shehanaz Gowsiya Jahangir  
**Date:** February 21, 2026  
**App Version:** Monefy 1.x (Free tier, Google Play)  
**Device:** Android 13 (Pixel 6 emulator)  
**Session Duration:** ~2 hours  
**OS Focus:** Android  

---

## Table of Contents
1. [Testing Approach](#testing-approach)
2. [Exploratory Testing Charters](#exploratory-testing-charters)
3. [Findings & Bug Report](#findings--bug-report)
4. [Charter Prioritisation](#charter-prioritisation)
5. [Risk Mitigation](#risk-mitigation)

---

## Testing Approach

I used a **charter-based exploratory testing** strategy, inspired by Session-Based Test Management (SBTM). Each charter has a clear mission, time-box, and area of focus. I deliberately tested across three dimensions:

- **Happy path** — does the core user journey work?
- **Edge cases** — what breaks at the boundaries?
- **Non-functional** — does the app feel trustworthy with real money data?

Monefy is a **personal finance tracker**. The fundamental user contract is: *"You record what you spend and earn, and the app keeps it accurate."* Any bug that violates that contract — wrong balance, lost entry, silent failure — is P0/P1 regardless of how cosmetically minor it appears.

---

## Exploratory Testing Charters

### Charter 1 — Core Expense Recording
> **Mission:** Explore how a user adds expenses across all categories and verify balance accuracy.

**Areas covered:**
- Adding a single expense via the circular category wheel
- Entering amounts using the in-app calculator (operators: +, −, ×, ÷)
- Selecting and saving a category
- Verifying the home screen balance updates correctly
- Adding multiple expenses in sequence and checking running total

**Time-boxed:** 25 minutes

---

### Charter 2 — Core Income Recording
> **Mission:** Explore how income entries affect the balance and interact with expense totals.

**Areas covered:**
- Adding income from the "+" (income) hemisphere of the wheel
- Selecting salary, deposit, and savings as income categories
- Verifying the net balance (income − expenses) is accurate
- Attempting to add a zero-value income entry
- Adding income on a past/future date

**Time-boxed:** 15 minutes

---

### Charter 3 — Account Management & Transfers
> **Mission:** Explore multi-account scenarios — transfers between cash and card accounts — to verify data integrity.

**Areas covered:**
- Switching between "Cash" and "Payment card" accounts
- Performing a transfer between accounts
- Verifying sending account is debited and receiving account is credited
- Checking the "All accounts" aggregated view reflects the transfer correctly (no double-counting)
- Attempting a transfer with insufficient balance (Balance leads negative value)

**Time-boxed:** 20 minutes

---

### Charter 4 — Budget Setup & Monitoring
> **Mission:** Explore whether the budget feature correctly constrains and tracks spending.

**Areas covered:**
- Enabling and configuring a budget limit
- Spending up to and beyond the budget threshold
- Observing the visual budget indicator behavior (progress bar)
- Changing the budget amount mid-period
- Disabling the budget and verifying all data persists

**Time-boxed:** 15 minutes

---

### Charter 5 — Date, Filter & Reporting Accuracy
> **Mission:** Explore time-based filtering to ensure historical data is retrievable and accurate.

**Areas covered:**
- Switching between Day / Week / Month / Year / All views
- Adding entries on the first and last day of a month
- Verifying entries appear in the correct time bucket
- Testing the interval selector (custom date range — Pro feature boundary)
- Checking the balance summary recalculates correctly per period

**Time-boxed:** 15 minutes

---

### Charter 6 — Settings, Data Export & Onboarding
> **Mission:** Explore configuration surfaces and data portability to understand reliability of stored data.

**Areas covered:**
- Currency and locale changes
- Enabling/disabling categories
- Data export to CSV (Google Drive)
- Data backup and restore
- Pro upgrade flow (paywall triggers and free tier graceful degradation)
- First-launch onboarding and initial balance setup

**Time-boxed:** 10 minutes

---

## Findings & Bug Report

### BUG-001 — Date picker allows future-dated expenses with no warning
**Severity:** P2 — Medium  
**Charter:** 2, 5  
**Steps to reproduce:**
1. Add a new expense.
2. Tap the date field and select a date 1 month in the future.
3. Save the entry.

**Expected:** Either a warning ("You are recording an expense in the future — confirm?") or restriction.  
**Actual:** Future-dated entry is saved silently. It appears invisible in the current Month view, confusing users who expect to see it.  
**Impact:** Users may think data was lost; support workload increases; financial summaries mislead.

---

### BUG-002 — Currency symbol overlaps amount text on long currency names
**Severity:** P3 — Low  
**Charter:** 6  
**Steps to reproduce:**
1. Go to Settings → Currency.
2. Select a currency with a long symbol (e.g., `CHF`, `KWD`).
3. Return to the home screen.

**Expected:** Amount and currency symbol render without overlap.  
**Actual:** Currency symbol overlaps the first digit of the balance on smaller screen sizes (tested on 5-inch viewport).  
**Impact:** Visual defect; functional operation unaffected. Low severity but reflects on app quality perception.

---

### BUG-003 — Both home screen toggle buttons show identical transaction statements
**Severity:** P2 — Medium  
**Charter:** 1, 5  
**Steps to reproduce:**
1. Open the app home screen.
2. Locate the two 3-line toggle buttons on the left and right sides of the balance display.
3. Tap the left toggle — note the statement shown.
4. Tap the right toggle — note the statement shown.

**Expected:** The left toggle shows the **expense** breakdown and the right toggle shows the **income** breakdown (or vice versa), giving the user two distinct filtered views.  
**Actual:** Both toggles display the same combined statement (both income and expense entries together), making the two controls functionally identical and redundant.  
**Impact:** Users cannot quickly isolate income vs expense transactions from the home screen. One toggle serves no unique purpose, degrading the core navigation UX.

---

### BUG-004 — Language change partially applies after dismissing premium paywall
**Severity:** P2 — Medium  
**Charter:** 6  
**Steps to reproduce:**
1. Go to Settings → Language.
2. Select a non-English language.
3. When the premium upgrade prompt appears, dismiss it without purchasing.
4. Return to the home screen and settings.

**Expected:** No language change is applied — the action is fully blocked behind the paywall. All UI elements remain in English.
**Actual:** The date format/language changes to the selected language, while all other UI text remains in English. A partial state change is applied despite the premium action not being completed.
**Impact:** Two distinct issues — (1) a free-tier user receives partial premium functionality without paying, violating the feature entitlement contract; (2) the mixed-language UI (localised dates, English labels) is confusing and inconsistent, potentially misrepresenting dates to users.

---

### OBSERVATION-001 — No biometric / PIN lock option in free tier
**Charter:** 6  
**Note:** The app stores sensitive personal finance data with no local authentication gate in the free tier. This is an expected free-tier limitation but represents a significant **security risk** users may not anticipate. This should be called out in onboarding or a tooltip.

---

### OBSERVATION-002 — No undo mechanism for deleted transactions
**Charter:** 1  
**Note:** Swiping to delete a transaction is immediate with no undo. Given that this is financial data, accidental deletion is irreversible without a full restore. An undo snackbar (e.g., 3-second window) is industry standard.

---

## Charter Prioritisation

| Priority | Charter | Reason |
|----------|---------|--------|
| **P1** | Charter 1 — Core Expense Recording | This is the primary user journey. If you can't record an expense correctly, the app's value proposition collapses. BUG-003 (duplicate toggle statements) lives here — it breaks home screen navigation for all users. |
| **P2** | Charter 5 — Date, Filter & Reporting | Financial apps live or die on reporting accuracy. BUG-001 (future-dated entries silently accepted) directly misleads users about their current period spending. |
| **P3** | Charter 3 — Account Management & Transfers | Multi-account is a key differentiator for Monefy over simple trackers. Verified no double-counting defect but warrants ongoing regression coverage. |
| **P4** | Charter 2 — Core Income Recording | Income recording is critical but generally simpler in implementation. Tested after expense flows confirm the shared infrastructure works. |
| **P5** | Charter 4 — Budget Setup & Monitoring | Budget is a secondary feature — valuable but not on every user's critical path. |
| **P6** | Charter 6 — Settings, Data Export & Onboarding | Important for data safety and first impressions, but typically a one-time surface. BUG-002 (currency overlap), BUG-004 (partial language change on paywall dismissal), and the security observation live here. |

**Prioritisation rationale:**  
I prioritised by the **financial accuracy impact** of a failure × **frequency of user interaction**. Expense recording happens every day; account balance inflation can erode user trust immediately; reporting errors affect every review cycle. Settings are important but touched infrequently.

---

## Risk Mitigation

### R1 — Financial Data Accuracy (Critical)
**Risk:** Incorrect balance calculation silently corrupts a user's financial picture.  
**Mitigation:**
- Implement end-to-end calculation tests covering all arithmetic operators and chained expressions.
- Add integration tests validating balance after every CRUD operation on transactions.
- Enforce database-level constraints: amounts must be non-null, non-zero, and numeric.

### R2 — Data Loss / Corruption
**Risk:** Transactions are lost due to app crash, OS interruption mid-write, or accidental deletion.  
**Mitigation:**
- Use SQLite transactions with rollback support (or Room database with write-ahead logging).
- Add automated backup tests that write data, simulate force-stop, restart, and verify data integrity.
- Implement crash reporting (e.g., Firebase Crashlytics) to capture write-path failures.
- Add an undo mechanism for destructive operations (delete transaction).

### R3 — Multi-Account Integrity
**Risk:** Transfers create phantom money or duplicate records, breaking net worth calculations.  
**Mitigation:**
- Atomic double-entry bookkeeping on every transfer (debit + credit in a single transaction).
- Regression tests specifically for "All Accounts" aggregation after transfers.
- Property-based tests asserting `sum(all accounts) == sum(all incomes) - sum(all expenses)` invariant at all times.

### R4 — Time Zone & Date Boundary Edge Cases
**Risk:** Entries recorded near midnight or while traveling across time zones appear in the wrong reporting period.  
**Mitigation:**
- Store all timestamps in UTC; convert to local time only at display layer.
- Boundary tests for 23:59 and 00:00 entries; parameterized tests across key time zones.
- User-facing time zone setting with explicit confirmation.

### R5 — Security & Privacy
**Risk:** Sensitive financial data is accessible without authentication on a shared/lost device.  
**Mitigation:**
- Implement biometric/PIN lock on app open and after a configurable idle timeout.
- Encrypt the local SQLite database at rest (SQLCipher or equivalent).
- Ensure exported CSVs are not written to public external storage.
- Security test: verify data is inaccessible via `adb backup` without user consent.

### R6 — Platform Fragmentation (Android)
**Risk:** UI rendering, touch targets, and navigation behavior differ across Android versions and OEM skins.  
**Mitigation:**
- Automated UI regression tests run on a device matrix (API 29, 31, 33, 35) via Firebase Test Lab or BrowserStack.
- Visual regression snapshots for the home screen, transaction list, and charts.
- Manual exploratory sessions on at least one low-end device (2 GB RAM) to expose memory-related issues.

### R7 — Free vs Pro Feature Boundary
**Risk:** Free-tier restrictions are enforced inconsistently, either blocking paying users or giving free users restricted access.  
**Mitigation:**
- Test all Pro-gated features with both a free and a simulated Pro account.
- Contract tests for the licensing/entitlement check so paywall logic is independently verifiable.
- Negative tests: confirm free-tier users see graceful degradation (not crashes) when accessing Pro surfaces.
