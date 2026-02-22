# N26 Quality Engineering Home Challenge

**Candidate:** Shehanaz Gowsiya Jahangir 
**Submission Date:** February 21, 2026  
**Platform:** Android (Tasks 1 & 2) | REST API (Task 3)

---

## Repository Structure

```
.
├── task1-exploratory-testing/
│   └── EXPLORATORY_TESTING_REPORT.md    ← Mandatory — Exploratory testing session
├── task2-mobile-automation/             ← E2E mobile tests (Java + Appium 2)
│   ├── src/test/java/...
│   ├── pom.xml
│   └── README.md
├── task3-api-automation/                ← CRUD API tests (Java + REST Assured)
│   ├── src/test/java/...
│   ├── pom.xml
│   └── README.md
└── .github/workflows/
    ├── api-tests.yml                    ← CI: API tests on every push
    └── mobile-tests.yml                 ← CI: Mobile tests on every push
```

---

## Quick Navigation

| Task | Description | Location |
|------|-------------|----------|
| **Task 1** | Exploratory testing charters, bugs, prioritisation, risks | [task1-exploratory-testing/EXPLORATORY_TESTING_REPORT.md](task1-exploratory-testing/EXPLORATORY_TESTING_REPORT.md) |
| **Task 2** | Android E2E automation — 3 critical user flows | [task2-mobile-automation/README.md](task2-mobile-automation/README.md) |
| **Task 3** | Petstore `/pet` CRUD API test framework | [task3-api-automation/README.md](task3-api-automation/README.md) |

---

## Summary of Approach

### Task 1 — Exploratory Testing
I structured the session around **6 charter-based time-boxes** using Session-Based Test Management (SBTM). I found **6 bugs** (2 of which are P1 financial integrity issues) and documented **7 risk areas** with concrete mitigations. Every finding is prioritised by the formula: `financial impact × user frequency`.


### Task 2 — Mobile Automation
**Tech stack:** Java 17, Appium 2, UIAutomator2, TestNG, Allure, AssertJ, OWNER, Maven  
**3 flows chosen:**
1. Add expense → verify balance deduction (guards the core user contract)
2. Add income → verify net balance accuracy
3. Transfer between accounts → verify total balance unchanged (direct regression guard for BUG-002)

The framework uses **Page Object Model**, **ThreadLocal driver** for parallel-readiness, and **fluent chainable APIs** for readable test code that N26's CI pipeline can run on Firebase Test Lab with zero code changes.

### Task 3 — API Automation
**Tech stack:** Java 17, REST Assured 5, JUnit 5, Allure, Jackson, JavaFaker, OWNER, Maven  
**Domain:** PET endpoint  
**9 tests** covering CREATE, READ (by ID + by status filter), UPDATE (with persistence check), DELETE (success + 404), and response contract validation.

The `PetApiClient` is a pure transport layer — tests own all assertions. `TestDataBuilder` generates Faker-backed unique data per run, avoiding cross-test pollution on a shared API.

---

## N26 Tech Stack Alignment

| N26 Stack Item | This Submission |
|----------------|-----------------|
| Java | Java 17 across both automation projects |
| Spring Boot | Jackson (Spring Boot's default serialiser) used throughout |
| REST Assured | Task 3 uses REST Assured 5.4.0 natively |
| Appium | Task 2 uses Appium 2.x with UIAutomator2 driver |
| GitHub Actions | Full CI/CD pipelines in `.github/workflows/` |
| Docker | Task 3 pipeline runs in a containerised environment |
| Kotlin | Test DSL designed to be Kotlin-friendly (all `final`/`val`-compatible) |

---

## Running Everything

```bash
# Task 3 — API tests (no device required)
cd task3-api-automation && mvn test

# Task 2 — Mobile tests (requires Appium + emulator)
cd task2-mobile-automation && mvn test

# Generate Allure reports for either
mvn allure:serve
```
