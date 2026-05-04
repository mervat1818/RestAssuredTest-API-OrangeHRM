# 🧪 OrangeHRM Recruitment API — Rest Assured Test Suite

> End-to-end API test automation for the [OrangeHRM](https://opensource-demo.orangehrmlive.com) Recruitment module, built with **Rest Assured**, **TestNG**, **AssertJ**, and **Allure Reporting**.

![Java](https://img.shields.io/badge/Java-11+-blue?logo=openjdk)
![Rest Assured](https://img.shields.io/badge/Rest%20Assured-5.4.0-green)
![TestNG](https://img.shields.io/badge/TestNG-7.9.0-orange)
![Allure](https://img.shields.io/badge/Allure-2.27.0-purple)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-black?logo=github)

---

## ✅ Test Coverage

| # | Test | Type | HTTP | Description |
|---|------|------|------|-------------|
| 1 | `addCandidate_shouldReturn200_andPersistRecord` | Happy Path | `POST` | Create a candidate and verify persistence + count |
| 2 | `deleteCandidate_shouldReturn200_andRemoveRecord` | Happy Path | `DELETE` | Delete a candidate and verify count decrease |
| 3 | `listCandidates_shouldMatchJsonSchema` | Contract | `GET` | Validate response against JSON Schema |
| 4 | `addCandidate_invalidData_shouldReturnError` | Negative (×4) | `POST` | Data-driven: missing fields, invalid email, bad vacancy, bad date |
| 5 | `deleteCandidate_nonExistingId_shouldReturnError` | Negative | `DELETE` | Delete non-existing candidate ID |
| 6 | `deleteCandidate_emptyList_shouldReturnError` | Negative | `DELETE` | Delete with empty IDs list |
| 7 | `addCandidate_withoutAuth_shouldReturn401orRedirect` | Security | `POST` | Attempt request without authentication |

> **Total: 10 test executions** (4 from DataProvider + 6 individual tests)

---

## 🏗️ Architecture & Design Patterns

```
src/test/java/com/orangehrm/api/
├── config/       ApiConfig.java               ← Constants & endpoints (Single Source of Truth)
├── client/       ApiClient.java               ← Singleton (shared RequestSpecification)
├── models/
│   └── request/  CandidateRequest.java        ← Builder pattern (Lombok @Builder)
│                 CandidateTestData.java        ← DTO for JSON test data mapping
│                 DeleteCandidateRequest.java
├── services/     AuthService.java             ← Service Layer (SRP)
│                 VacancyService.java
│                 CandidateService.java
├── tests/        BaseTest.java                ← @BeforeSuite login/setup
│                 CandidateApiTest.java         ← Tests with AssertJ + DataProvider
└── utils/

src/test/resources/
├── testdata/     invalid-candidates.json      ← External test data (Data-Driven)
│                 candidate-schema.json         ← JSON Schema for contract testing
├── testng.xml                                 ← Suite configuration
└── allure.properties                          ← Allure report config
```

| Pattern | Where | Why |
|---------|-------|-----|
| **Singleton** | `ApiClient` — shared `RequestSpecification` | One authenticated session for all tests |
| **Builder** | `CandidateRequest` via Lombok `@Builder` | Clean, readable payload construction |
| **Service Layer** | `AuthService`, `CandidateService`, `VacancyService` | Separation of concerns (SRP) |
| **Data-Driven Testing** | `@DataProvider` + JSON file | Scalable negative scenarios without code changes |
| **Base Test** | `BaseTest` — centralised `@BeforeSuite` | DRY setup across all test classes |
| **Contract Testing** | JSON Schema Validator | Ensures API response structure consistency |

---

## 🔐 Authentication

OrangeHRM v5 uses **cookie-based session auth**:

1. `AuthService.login()` performs a browser-like login flow (`GET /auth/login` → extract CSRF → `POST /auth/validate`)
2. Extracts session cookies and `XSRF-TOKEN` from the response
3. Injects them into `ApiClient` as cookies + `X-XSRF-TOKEN` header on all subsequent requests

> No hardcoded tokens — session is established dynamically before the suite starts.

---

## 🚀 Getting Started

### Prerequisites

- **Java 11+**
- **Maven 3.6+**

### Run Tests

```bash
# Clone the repository
git clone <your-repo-url>
cd RestAssuredTestAPI

# Copy environment variables and fill in credentials
cp .env.example .env

# Run all tests
mvn clean test

# Run a specific test class
mvn clean test -Dtest=CandidateApiTest

# Run a specific test method
mvn clean test -Dtest=CandidateApiTest#addCandidate_shouldReturn200_andPersistRecord

# Run tests + open Allure report
mvn clean test allure:serve
```

---

## 📊 Allure Reporting

This project integrates **Allure Report** with rich metadata:

- `@Epic`, `@Feature`, `@Story` — for BDD-style grouping
- `@Severity` — for priority classification
- `@Description` — for detailed test documentation
- Full request/response logging via `allure-rest-assured`

```bash
# Generate and open report locally
mvn allure:serve

# Generate report as static HTML
mvn allure:report
# Report available at: target/site/allure-maven-plugin/index.html
```

---

## ⚙️ CI/CD — GitHub Actions

Tests run automatically on every `push` and `pull_request` to `main`/`master`:

- ✅ Runs full test suite on Ubuntu with JDK 17
- 📊 Generates Allure Report as a downloadable artifact
- 🌐 Publishes Allure Report to GitHub Pages (on `main` push)

See [`.github/workflows/api-tests-allure.yml`](.github/workflows/api-tests-allure.yml)

---

## 🔑 Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| **Dynamic `vacancyId`** | Fetched from `GET /vacancies` at runtime; no hardcoding |
| **Unique email per run** | Uses `System.currentTimeMillis()` suffix to avoid conflicts on shared demo |
| **Count-based verification** | Candidate count checked before/after operations to prove persistence |
| **External test data (JSON)** | Add new negative scenarios by editing JSON only — zero code changes |
| **No `Thread.sleep()`** | Rest Assured is synchronous; no artificial waits needed |
| **Unauthenticated spec** | Security test builds a fresh `RequestSpecBuilder` without cookies |

---

## 📁 Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 11+ | Language |
| Rest Assured | 5.4.0 | HTTP client for API testing |
| TestNG | 7.9.0 | Test framework + DataProvider |
| AssertJ | 3.25.3 | Fluent assertions |
| Allure | 2.27.0 | Rich HTML reporting |
| Lombok | 1.18.32 | Boilerplate reduction |
| Jackson | 2.17.0 | JSON serialization/deserialization |
| Maven Surefire | 3.2.5 | Test execution plugin |
