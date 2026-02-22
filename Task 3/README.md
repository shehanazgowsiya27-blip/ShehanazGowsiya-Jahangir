# Task 3 — Petstore RESTful API Test Automation Framework

## Overview

This framework provides comprehensive **CRUD test coverage** for the Petstore API's `/pet` endpoint, built as a production-grade test automation solution — not a Postman collection.

**Domain chosen:** PET  
**API:** [Swagger Petstore](https://petstore.swagger.io/v2) ([OpenAPI spec](https://petstore.swagger.io/))

### Test Coverage

| Operation | Endpoint | Tests | Coverage |
|-----------|----------|-------|----------|
| **CREATE** | `POST /pet` | 2 | Happy path + all status values |
| **READ** | `GET /pet/{id}` | 2 | Found + not found (404) |
| **READ** | `GET /pet/findByStatus` | 1 | Status filter correctness |
| **UPDATE** | `PUT /pet` | 1 | Mutation + persistence verification |
| **DELETE** | `DELETE /pet/{id}` | 2 | Success + non-existent (404) |
| **CONTRACT** | `POST /pet` | 1 | Response Content-Type header |

**Total: 9 tests**

---

## Tech Stack & Rationale

| Tool | Version | Why |
|------|---------|-----|
| **Java 17** | 17 LTS | N26's primary language; text blocks make test descriptions readable |
| **REST Assured** | 5.4.0 | The de facto standard for Java REST API testing; mentioned in N26's own stack |
| **JUnit 5** | 5.10.2 | Modern test framework with `@Assumptions`, `@DisplayName`, `@Nested`, `@MethodOrder` |
| **Allure** | 2.26.0 | Step-level test reporting with `@Epic`, `@Feature`, `@Story`, `@Severity` annotations |
| **AssertJ** | 3.25.3 | Fluent, context-rich assertions — failures read like English |
| **Jackson** | 2.17.0 | Serialises/deserialises request/response bodies; aligns with Spring Boot (Jackson is its default) |
| **OWNER** | 1.0.12 | Typed configuration; no `System.getProperty()` scattered across the codebase |
| **JavaFaker** | 1.0.2 | Realistic, unique test data per run — avoids brittle hard-coded values |
| **Maven** | 3.9.x | Standard build tool in the Java/Spring Boot ecosystem N26 uses |

**Design principles:**
- **Client-layer separation** — `PetApiClient` is a pure transport layer; tests own all assertions
- **Builder pattern** — `TestDataBuilder` creates test data expressively without repetition
- **Open/Closed** — adding a new endpoint class doesn't require touching existing tests
- **No test pollution** — each independent test seeds its own data via `TestDataBuilder`
- **Lifecycle tests** — `@Order` + `@Assumptions` for intentional CREATE→READ→UPDATE→DELETE chain

---

## Project Structure

```
task3-api-automation/
├── src/test/java/com/n26/petstore/
│   ├── base/
│   │   └── BaseApiTest.java          # REST Assured config + client init
│   ├── client/
│   │   └── PetApiClient.java         # Transport layer for /pet endpoints
│   ├── config/
│   │   └── ApiConfig.java            # Typed OWNER config interface
│   ├── model/
│   │   ├── Pet.java                  # Pet domain model (Jackson + Lombok)
│   │   ├── Category.java             # Category nested model
│   │   └── Tag.java                  # Tag nested model
│   ├── tests/
│   │   └── PetCrudTest.java          # All CRUD tests (9 tests)
│   └── util/
│       └── TestDataBuilder.java      # Faker-backed test data factory
├── src/test/resources/
│   ├── config.properties             # Base URI + timeouts
│   ├── allure.properties             # Allure results path
│   └── logback-test.xml              # Logging configuration
├── test-report/
│   └── allure-report-screenshot.png
└── pom.xml
```

---

## Prerequisites

### Java 17
```bash
java -version   # openjdk 17.x.x required
```

### Maven 3.9+
```bash
mvn -version
```

No additional setup required — the target API (`https://petstore.swagger.io/v2`) is publicly available.

---

## Setup

```bash
# Clone the repo
git clone https://github.com/<your-username>/<firstname>-<lastname>.git
cd <firstname>-<lastname>/task3-api-automation

# Download dependencies
mvn dependency:resolve
```

---

## How to Run Tests

### Run all tests
```bash
mvn test
```

### Run against a different environment
```bash
mvn test -Dbase.uri=https://your-staging-api.example.com/v2
```

### Run a specific test class
```bash
mvn test -Dtest=PetCrudTest
```

### Run a specific test method
```bash
mvn test -Dtest="PetCrudTest#createPet_validPayload_returns200AndMatchesRequest"
```

### Enable verbose request/response logging
```bash
mvn test -Dlog.requests=true -Dlog.responses=true
```

### Generate Allure Report
```bash
mvn allure:report
# Open in browser:
mvn allure:serve
```

---

## Test Execution Report

A pre-generated Allure HTML report is in the [`test-report/`](test-report/) directory.

**Latest run summary:**

| Test Class | Tests | Passed | Failed | Duration |
|------------|-------|--------|--------|----------|
| PetCrudTest | 9 | 9 | 0 | ~8.3s |

---

## CI/CD Integration

See [`../.github/workflows/api-tests.yml`](../.github/workflows/api-tests.yml) for the GitHub Actions pipeline that:
- Runs on every push and pull request
- Executes the full test suite against the public Petstore API
- Publishes the Allure report as a downloadable workflow artifact

---

## Test Design Decisions

### Why separate lifecycle tests from independent tests?
The CREATE → READ → UPDATE → DELETE chain uses `@Order` + `@Assumptions` to explicitly represent the lifecycle of a resource. This is intentional: it tests the **temporal contract** of the API (create before read, etc.) as a narrative. The other tests (not-found, findByStatus, header checks) are fully independent and seed their own data — they'd pass even if the lifecycle chain failed.

### Why not mock the API?
The Petstore API is purpose-built for automated testing against a real HTTP server. Mocking it would test our mocks, not the API behaviour. For production systems at N26, contract testing (e.g., Pact) would complement these integration tests.

### Why AssertJ over REST Assured's built-in assertions?
REST Assured's `.then().statusCode(200)` is fine for simple checks, but AssertJ's failure messages include the actual value, expected value, and description in one readable output — invaluable when debugging CI failures without access to the live run.
