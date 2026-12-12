# Toolshop UI & API Testing

<!-- CI badge: add after Phase 10, e.g.
[![Tests](https://github.com/AhinsaAru/toolshop-ui-api-testing/actions/workflows/tests.yml/badge.svg)](https://github.com/AhinsaAru/toolshop-ui-api-testing/actions/workflows/tests.yml)
-->

A QA portfolio project that combines manual testing with UI and API automation for
[Toolshop](https://practicesoftwaretesting.com), a practice e-commerce site
(Sprint 5), and its [REST API](https://api.practicesoftwaretesting.com/api/documentation).

It covers the full QA workflow: a test plan, designed test cases, defect reports, a
Selenium Page Object Model framework, Rest Assured API tests with OpenAPI contract
validation, Postman/Newman collections, and GitHub Actions CI.

> **Status: work in progress.** See [Project status](#project-status) for what is finished.

---

## Results

<!-- Fill in from real runs only. -->

| Suite | Tests | Passed | Failed | Skipped | Browser |
|---|---|---|---|---|---|
| Smoke (UI) | _TBD_ | _TBD_ | _TBD_ | _TBD_ | Chrome |
| Regression (UI) | _TBD_ | _TBD_ | _TBD_ | _TBD_ | Chrome |
| Cross-browser (UI) | 86 | 86 | 0 | 0 | Chrome, Edge |
| API | _TBD_ | _TBD_ | _TBD_ | _TBD_ | – |
| Postman / Newman | _TBD_ | _TBD_ | _TBD_ | _TBD_ | – |

Manual testing so far:

- **44** designed test cases across 9 modules, **18** of them marked as automation candidates ([test-cases.csv](docs/test-cases.csv)).
- **12** defect reports from the deliberately buggy version, each with steps, expected vs actual results and a screenshot ([bug-reports/](docs/bug-reports/README.md)).

---

## Tech stack

| Area | Tool |
|---|---|
| Language / build | Java 17, Maven |
| UI automation | Selenium WebDriver 4.55.0 (Selenium Manager handles the browser drivers) |
| Test runner | TestNG 7.12.0 |
| Reporting | ExtentReports 5.1.2 (HTML report, screenshot on failure) |
| API automation | Rest Assured 7.0.0, Jackson 2.23.0 |
| Contract testing | JSON Schema Validator 3.0.9, Atlassian `openapi-request-validator-restassured` 3.0.0 (validates responses against the Swagger/OpenAPI spec) |
| Manual API testing | Postman + Newman |
| Defect tracking | Jira |
| CI | GitHub Actions |
| Browsers | Chrome, Microsoft Edge |

---

## Architecture

Each layer talks only to the layer directly below it. Assertions live only in the test layer.

```text
┌─────────────────────────────────────────────────────────────┐
│ 1. Tests (TestNG)        UI tests          |  API tests      │  ← assertions only here
├─────────────────────────────────────────────────────────────┤
│ 2.                       Page objects +    |  API clients    │
│                          components        |  (one/resource) │
├─────────────────────────────────────────────────────────────┤
│ 3.                       BasePage +        |  SpecBuilder +  │
│                          DriverFactory     |  auth + OpenAPI │
│                                            |  validation     │
├─────────────────────────────────────────────────────────────┤
│ 4.                       Toolshop web UI   |  Toolshop API   │
└─────────────────────────────────────────────────────────────┘
 Shared: ConfigReader, TestDataFactory, listeners, reports
```

Key design decisions:

- **Page Object Model with components.** One class per page. Repeated parts (header, product card, filter sidebar) are separate component classes.
- **Locator priority:** `data-test` attributes first, then `id`, then CSS. No absolute XPath.
- **No assertions in page objects.** Pages expose state (`getErrorMessage()`) and the tests assert on it.
- **Explicit waits only.** The wait helpers live in `BasePage`, and `Thread.sleep` is never used.
- **Thread-safe driver.** `DriverFactory` keeps the WebDriver in a `ThreadLocal`.
- **API tests call client methods** (`cartClient.addItem(...)`), never raw `given()/when()` chains.
- **Swagger contract validation.** An `OpenApiValidationFilter` on the shared `SpecBuilder` checks every API response against the OpenAPI spec. Any mismatch between the spec and the API is reported as a defect.
- **Independent tests.** Each test creates its own data through `TestDataFactory` or the API clients.

---

## Project structure

```text
toolshop-ui-api-testing/
├── .github/workflows/        CI pipeline (Phase 10)
├── docs/                     test-plan.md, test-cases.csv, api-coverage.md, bug-reports/
├── postman/                  Postman collection and environment (Phase 8)
├── testng/                   smoke.xml, regression.xml, api.xml, cross-browser.xml
├── pom.xml
└── src/
    ├── main/java/com/ahinsa/toolshop/
    │   ├── config/           ConfigReader
    │   ├── driver/           DriverFactory, BrowserType (CHROME, EDGE)
    │   ├── pages/            BasePage, HomePage, LoginPage, RegisterPage, ProductDetailsPage, CartPage
    │   │   ├── checkout/     SignInStep, BillingAddressStep, PaymentStep, OrderConfirmationPage
    │   │   ├── account/      AccountPage, ProfilePage, InvoicesPage, FavoritesPage
    │   │   └── components/   HeaderComponent, ProductCardComponent, FilterSidebarComponent
    │   ├── api/              SpecBuilder
    │   │   ├── clients/      AuthClient, ProductsClient, CartClient, UsersClient, InvoicesClient
    │   │   └── models/       request/response POJOs
    │   ├── data/             TestDataFactory, models/User, Address, RegistrationForm, RegistrationField
    │   └── utils/            ScreenshotUtil, JsonUtil
    └── test/
        ├── java/com/ahinsa/toolshop/
        │   ├── base/         BaseUiTest, BaseApiTest
        │   ├── ui/           UI test classes
        │   ├── api/          API and contract test classes
        │   ├── dataproviders/ AuthDataProvider, RegistrationDataProvider
        │   └── listeners/    ExtentReportListener
        └── resources/        config.properties, testdata/, schemas/, openapi/
```

---

## How to run

### Prerequisites

- JDK 17 or newer
- Maven 3.9+
- Google Chrome and/or Microsoft Edge (Selenium Manager downloads the matching driver automatically)

### Configure

Copy the example config. The real file is git-ignored, so credentials are never committed.

```bash
cp src/test/resources/config.properties.example src/test/resources/config.properties
```

| Key | Example | Purpose |
|---|---|---|
| `base.url` | `https://practicesoftwaretesting.com` | Web UI under test |
| `api.base.url` | `https://api.practicesoftwaretesting.com` | REST API under test |
| `browser` | `chrome` or `edge` | Default browser when the suite does not set one |
| `customer.email` / `customer.password` | demo test account | Reserved for tests that need the seeded demo account. Login tests register their own throwaway account through the API instead. Can also be set with `-Dcustomer.password=...` or the `CUSTOMER_PASSWORD` environment variable. |

### Run

```bash
mvn clean test-compile                                     # compile only
mvn test -Dsurefire.suiteXmlFiles=testng/smoke.xml          # smoke UI tests
mvn test -Dsurefire.suiteXmlFiles=testng/regression.xml     # full UI regression
mvn test -Dsurefire.suiteXmlFiles=testng/cross-browser.xml  # Chrome then Edge (sequential)
mvn test -Dsurefire.suiteXmlFiles=testng/api.xml            # API + contract tests
```

### Reports

- **ExtentReports:** `ExtentReports/TestReport.html`
- **Failure screenshots:** `screenshots/`. They are linked inside the report with relative paths, so the report still works after it is downloaded from CI.
- **Failure diagnostics:** every failed UI test also gets the browser console errors and any API calls that returned HTTP 400+, in the report and in the Maven output, to tell a test bug from a site problem.

<!-- Add report screenshots here after real runs, e.g. ![Extent report](docs/images/extent-report.png) -->

Tests run sequentially to keep load on the public demo site low.

---

## Project status

| # | Phase | Status |
|---|---|---|
| 1 | Test plan | ✅ Done |
| 2 | Test cases | ✅ Done |
| 3 | Defect reports | ✅ Done (12 reports) |
| 4 | Framework skeleton | ✅ Done |
| 5 | UI core (config, driver, BasePage, reporting, smoke test) | ✅ Done |
| 6 | Page objects and UI tests | ✅ Done: batches 1–4 (login, search and filters, product details, cart, guest checkout, account profile) |
| 7 | Data-driven and cross-browser (Chrome, Edge) | ✅ Done: login and registration negatives read from JSON; full UI suite on Chrome and Edge |
| 8 | Postman + Newman | ⏳ Planned |
| 9 | API framework + Swagger/OpenAPI contract tests | ⏳ Planned |
| 10 | GitHub Actions CI | ⏳ Planned |
| 11 | README | 🔄 This file. Results are filled in after real runs. |

---

## Documentation

- [Test plan](docs/test-plan.md): scope, approach, environments, entry/exit criteria, risks
- [Test cases](docs/test-cases.csv): designed with boundary value analysis and equivalence partitioning
- [Bug reports](docs/bug-reports/)
- API coverage (`docs/api-coverage.md`): added in Phase 9

---

## What I learned

<!-- Write in your own words at the end of the project. -->

- _TBD_
