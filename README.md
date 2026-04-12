# OrangeHRM Recruitment Candidate API — Rest Assured Test Suite

## Overview

Automated API tests for the [OrangeHRM](https://opensource-demo.orangehrmlive.com) recruitment module using **Rest Assured** (Java), **TestNG**, and **AssertJ**.

### Test Scenarios

| # | Test Method | Endpoint | HTTP Method |
|---|---|---|---|
| 1 | `addCandidate_shouldReturn200_andPersistRecord` | `/api/v2/recruitment/candidates` | POST |
| 2 | `deleteCandidate_shouldReturn200_andRemoveRecord` | `/api/v2/recruitment/candidates` | DELETE |

---

## Architecture & Design Patterns

```
src/test/java/com/orangehrm/api/
├── config/       ApiConfig.java           ← Single Source of Truth (all constants)
├── client/       ApiClient.java           ← Singleton pattern (shared RequestSpec)
├── models/
│   ├── request/  CandidateRequest.java    ← Builder pattern (Lombok @Builder)
│   └── request/  DeleteCandidateRequest.java
├── services/     AuthService.java         ← Service Layer (SRP)
│                 VacancyService.java
│                 CandidateService.java
└── tests/        BaseTest.java            ← @BeforeSuite login/setup
                  CandidateApiTest.java    ← Tests with AssertJ assertions
```

| Pattern | Where |
|---|---|
| **Singleton** | `ApiClient` — shared `RequestSpecification` |
| **Builder** | `CandidateRequest`, `DeleteCandidateRequest` via Lombok |
| **Service Layer** | `AuthService`, `VacancyService`, `CandidateService` |
| **Base Test** | `BaseTest` — centralised setup |

---

## Prerequisites

- **Java 11+**
- **Maven 3.6+**

---

## Running the Tests

```bash
# Clone the repository
git clone <your-repo-url>
cd RestAssuredTestAPI

# Run tests
mvn test

# Run with console output visible
mvn test -Dsurefire.useFile=false
```

---

## Authentication

OrangeHRM v5 uses **cookie-based session auth**:
1. `AuthService.login()` calls `POST /api/v2/auth/login`
2. Extracts `XSRF-TOKEN` cookie from the response
3. Injects it as both a cookie and an `X-XSRF-TOKEN` header on all subsequent requests

No hardcoded tokens — session is established dynamically before the suite starts.

---

## Key Decisions

- **Dynamic `vacancyId`** — fetched from `GET /api/v2/recruitment/vacancies` at runtime; no hardcoding.
- **Unique email** — uses `System.currentTimeMillis()` suffix to avoid conflicts on the shared demo site.
- **Count-based verification** — candidate count is checked before add and after delete to prove persistence/removal.
- **No `Thread.sleep()`** — Rest Assured is synchronous by nature; no artificial waits needed.
