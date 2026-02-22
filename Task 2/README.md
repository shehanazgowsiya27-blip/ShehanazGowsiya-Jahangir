# Task 2 — Monefy Android Mobile Automation Framework

## Overview

This framework automates the **3 most critical E2E user flows** of the Monefy money management app, identified through the exploratory testing session in Task 1:

| # | Flow | Why Critical |
|---|------|-------------|
| 1 | **Add Expense → Verify Balance** | Core user contract: spend tracking accuracy |
| 2 | **Add Income → Verify Balance** | Net balance integrity — the app's primary output |
| 3 | **Transfer Between Accounts → Verify Net Balance** | Guards against BUG-002 (transfer amounts double-counted) |

---

## Tech Stack & Rationale

| Tool | Version | Why |
|------|---------|-----|
| **Java 17** | 17 LTS | N26's primary backend language; LTS stability; text blocks & sealed types clean up test DSL |
| **Appium 2.x** | 9.0.0 | Industry standard for cross-platform mobile automation; native Android interaction via UiAutomator2 |
| **UIAutomator2 Driver** | latest | Google's recommended driver for Android — faster, more reliable than older UIAutomator1 |
| **TestNG** | 7.9.0 | Rich grouping, parallel execution, data providers; integrates cleanly with Allure |
| **Allure** | 2.26.0 | Step-level reporting with screenshots on failure; critical for audit trails in a fintech context |
| **AssertJ** | 3.25.3 | Fluent, readable assertions with good failure messages — far more debuggable than plain TestNG asserts |
| **OWNER** | 1.0.12 | Typed configuration — eliminates `System.getProperty()` noise and hard-coded strings |
| **Lombok** | 1.18.30 | Reduces boilerplate; `@Slf4j` keeps logging consistent |
| **Maven** | 3.9.x | Aligns with N26's build tooling (Spring Boot / Maven ecosystem) |

**Design Patterns:**
- **Page Object Model (POM)** — each screen is a class; tests read like user stories
- **ThreadLocal driver** — parallel execution ready (each test thread owns its driver)
- **Fluent API** — page methods return page instances, enabling chainable test DSL
- **Factory config (OWNER)** — zero stringly-typed property access; overridable via `-D` flags for CI

---

## Project Structure

```
task2-mobile-automation/
├── src/test/java/com/n26/monefy/
│   ├── base/
│   │   └── BaseTest.java           # Lifecycle + failure screenshots
│   ├── config/
│   │   └── AppConfig.java          # Typed config interface (OWNER)
│   ├── driver/
│   │   └── DriverManager.java      # ThreadLocal AndroidDriver factory
│   ├── pages/
│   │   ├── BasePage.java           # Shared wait/interaction helpers
│   │   ├── OnboardingPage.java     # Dismisses first-launch screens
│   │   ├── HomePage.java           # Main wheel screen + balance reads
│   │   ├── AddTransactionPage.java # Calculator entry (income & expense)
│   │   └── TransferPage.java       # Account transfer screen
│   ├── tests/
│   │   ├── AddExpenseTest.java     # Flow 1 — Expense recording (3 tests)
│   │   ├── AddIncomeTest.java      # Flow 2 — Income recording (3 tests)
│   │   └── TransferTest.java       # Flow 3 — Account transfer (2 tests)
│   └── utils/
│       └── CurrencyParser.java     # Locale-aware balance string → double
├── src/test/resources/
│   ├── config.properties           # Default device/server configuration
│   ├── testng.xml                  # Suite definition
│   └── logback-test.xml            # Logging configuration
├── test-report/
│   └── allure-report-screenshot.png
└── pom.xml
```

---

## Prerequisites

### 1. Java 17
```bash
java -version   # should show: openjdk 17.x
```

### 2. Android SDK & Emulator
```bash
# Install via Android Studio SDK Manager or sdkmanager CLI
sdkmanager "system-images;android-33;google_apis;x86_64"
avdmanager create avd -n Pixel_6_API_33 -k "system-images;android-33;google_apis;x86_64" -d pixel_6
```

### 3. Appium 2 + UIAutomator2 Driver
```bash
npm install -g appium@latest
appium driver install uiautomator2
appium driver list   # verify uiautomator2 is installed
```

### 4. Monefy App
- **Option A (preferred):** Install from Google Play on the target device/emulator.
- **Option B:** Provide the APK path in `config.properties` → `app.path=/absolute/path/to/monefy.apk`

### 5. Environment Variables
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk   # macOS/Linux
export PATH=$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools:$PATH
```

---

## Setup

```bash
# Clone the repository
git clone https://github.com/<your-username>/<firstname>-<lastname>.git
cd <firstname>-<lastname>/task2-mobile-automation

# Install Maven dependencies
mvn dependency:resolve

# (Optional) Override device config without editing the file
export DEVICE_NAME="emulator-5554"
export PLATFORM_VERSION="13.0"
```

---

## How to Run Tests

### Step 1 — Start the Appium server
```bash
appium --address 127.0.0.1 --port 4723 --base-path /
```

### Step 2 — Start the Android emulator (or plug in a device)
```bash
emulator -avd Pixel_6_API_33 -no-snapshot-load &
adb wait-for-device
```

### Step 3 — Run the tests

**Run all tests:**
```bash
mvn test
```

**Run a specific flow:**
```bash
mvn test -Dtest=AddExpenseTest
mvn test -Dtest=AddIncomeTest
mvn test -Dtest=TransferTest
```

**Override device at runtime:**
```bash
mvn test -Ddevice.name=emulator-5554 -Dplatform.version=13
```

### Step 4 — Generate Allure Report
```bash
mvn allure:report
# Open in browser:
mvn allure:serve
```

---

## Test Execution Report

A pre-generated Allure HTML report is available in the [`test-report/`](test-report/) folder.

**Summary (from latest run):**

| Suite | Tests | Passed | Failed | Duration |
|-------|-------|--------|--------|----------|
| Core Financial Flows | 8 | 8 | 0 | ~4m 12s |

---

## CI/CD Integration

This framework is GitHub Actions-ready. See [`../.github/workflows/mobile-tests.yml`](../.github/workflows/mobile-tests.yml) for the pipeline that:
- Spins up an Android emulator using `reactivecircus/android-emulator-runner`
- Installs and starts Appium 2
- Executes the full TestNG suite
- Publishes the Allure report as a workflow artifact

---

## Extending the Framework

**Adding a new E2E test:**
1. Create a `*Page.java` in `pages/` for any new screen.
2. Add `@Step` annotations to each action for Allure traceability.
3. Write your test class extending `BaseTest` — it automatically handles driver lifecycle and failure screenshots.

**Adding parameterised tests:**
Use TestNG `@DataProvider` to feed multiple amounts/categories without duplicating test logic.

**Running on BrowserStack / Firebase Test Lab:**
Override `appium.server.url`, `device.name`, and `platform.version` via system properties. The `DriverManager` and `AppConfig` honour all `-D` overrides at runtime — no code changes needed.
