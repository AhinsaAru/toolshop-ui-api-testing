# Toolshop UI & API Testing

[![Tests](https://github.com/AhinsaAru/toolshop-ui-api-testing/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/AhinsaAru/toolshop-ui-api-testing/actions/workflows/tests.yml)

A QA portfolio project that combines manual testing with UI and API automation for
[Toolshop](https://practicesoftwaretesting.com), a practice e-commerce site
(Sprint 5), and its [REST API](https://api.practicesoftwaretesting.com/api/documentation).

It covers the full QA workflow: a test plan, designed test cases, defect reports, a
Selenium Page Object Model framework, Rest Assured API tests with OpenAPI contract
validation, a Postman collection run with Newman, and GitHub Actions CI.

> **Status:** phases 1–11 are done. CI runs the API and Postman suites on GitHub. The UI suite runs locally, because the web site blocks GitHub's runners. See [Project status](#project-status) and [Known limitations](#known-limitations).

---

## Results

Numbers are from real runs. "Skipped" tests are known defects: each one skips only while the reported symptom is still there, and runs as a normal check once the defect is fixed.

| Suite | Tests | Passed | Failed | Skipped | Run on |
|---|---|---|---|---|---|
| Smoke (UI) | 5 | 5 | 0 | 0 | Chrome, headless |
| Regression (UI) | 57 | 48 | 0 | 9 | Chrome, headless |
| Cross-browser (UI) | 108 | 89 | 1 | 18 | Chrome, Edge: an earlier run, with the 54 regression tests that existed then in each browser. The failure was the Google sign-in test in Edge: the popup stayed on Toolshop's redirect URL and never reached Google. It passed when rerun alone in Edge, so it is recorded as a one-off, not a defect. |
| API (Rest Assured + contract) | 38 | 30 | 0 | 8 | Local run |
| Postman / Newman | 85 assertions in 18 requests | 83 | 0 | 2 | Newman 6.2.3 |

Manual testing and defects:

- **58** designed test cases across 9 modules; **25** marked for automation and 1 partly ([test-cases.csv](docs/test-cases.csv)).
- **27** defect reports ([bug-reports/](docs/bug-reports/README.md)):
  - 12 found on the deliberately buggy version of the site,
  - 5 on the standard site (UI),
  - 10 on the standard API, found by the Postman tests, the OpenAPI contract filter, a Rest Assured negative test and a check made before automating an endpoint. Two of them are functional bugs: the API accepts an email address without "@" (#22), and one customer can read another's favorite (#26).
- API coverage: **22 of 88** spec operations tested, with a reason for each one that is not ([api-coverage.md](docs/api-coverage.md)).

---

## Tech stack

| Area | Tool |
|---|---|
| Language / build | Java 21, Maven |
| UI automation | Selenium WebDriver 4.55.0 (Selenium Manager handles the browser drivers) |
| Test runner | TestNG 7.12.0 |
| Reporting | ExtentReports 5.1.2 (HTML report, screenshot and browser diagnostics on failure) |
| API automation | Rest Assured 7.0.0 (Apache HttpClient 5), Jackson 2.23.0 |
| Contract testing | Atlassian `openapi-request-validator-restassured` 3.0.0 (every response checked against the OpenAPI spec) |
| JSON schema validation | networknt `json-schema-validator` 2.0.1 (the version the Atlassian validator is built against) |
| Manual API testing | Postman, run from the command line with Newman 6.2.3 and newman-reporter-htmlextra 1.23.1 |
| Defect reports | Jira, with Markdown copies in the repository |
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

**UI**

- **Page Object Model with components.** One class per page. Repeated parts (header, product card, filter sidebar) are separate component classes.
- **Locator priority:** `data-test` attributes first, then `id`, then CSS. No absolute XPath.
- **No assertions in page objects.** Pages expose state (`getErrorMessage()`) and the tests assert on it.
- **Explicit waits only.** The wait helpers live in `BasePage`, and `Thread.sleep` is never used.
- **Thread-safe driver.** `DriverFactory` keeps the WebDriver in a `ThreadLocal`. Headless mode (for CI) uses a 1920×1080 window, so the layout matches a desktop browser.

**API**

- **API tests call client methods** (`cartClient.addItem(...)`), never raw `given()/when()` chains.
- **Every response is checked against the OpenAPI spec.** An `OpenApiValidationFilter` on the shared `SpecBuilder` does this. Only responses are validated, because negative tests send invalid requests on purpose.
  - Reported spec mismatches are listed by name in `OpenApiContract`, each with a narrow rule (path, status, message and JSON field). Any other mismatch fails the test.
  - `ContractTests` check each reported mismatch with no exceptions, so a fix or a new mismatch is noticed.
- **The spec is OpenAPI 3.2.0**, which the validator cannot parse yet. It gets an in-memory copy relabelled 3.1.0, without the HTTP `QUERY` operations (the only 3.2-only feature). The file itself is unchanged.
- **Two kinds of validation.** The OpenAPI filter checks the contract. JSON Schema files (`schemas/product.json`, `product-page.json`) check our business expectations, which the spec does not require, for example price > 0 and required brand and category.
- **Log in once.** `AuthClient` caches one token per user.
- **Request chaining.**
  - Cart: create → add → read, update or remove.
  - Order: new customer → cart → postcode lookup → invoice → invoice detail → invoice list.
- **Exact money checks** with `BigDecimal`.

**Data and safety**

- **Independent tests, no shared accounts.** Every test that needs a user registers a throwaway one through the API (`@example.com`, generated password). There are no credentials in the repo or in CI.
- **Low load on the public demo site.** Everything runs sequentially, there are no stress loops, and failed logins only happen on throwaway accounts.

---

## Project structure

```text
toolshop-ui-api-testing/
├── .github/workflows/tests.yml   CI: API → headless UI → Newman, reports uploaded as artifacts
├── docs/                         test-plan.md, test-cases.csv, api-coverage.md, bug-reports/
├── postman/                      collection, environment, README
├── testng/                       smoke.xml, regression.xml, api.xml, cross-browser.xml
├── package.json                  Newman versions and the npm run test:postman script
├── pom.xml
└── src/
    ├── main/java/com/ahinsa/toolshop/
    │   ├── config/           ConfigReader
    │   ├── driver/           DriverFactory, BrowserType (CHROME, EDGE)
    │   ├── pages/            BasePage, HomePage, LoginPage, ForgotPasswordPage, RegisterPage, ProductDetailsPage, CartPage
    │   │   ├── checkout/     SignInStep, BillingAddressStep, PaymentStep, OrderConfirmationPage
    │   │   ├── account/      AccountPage, ProfilePage
    │   │   └── components/   HeaderComponent, ProductCardComponent, FilterSidebarComponent
    │   ├── api/              SpecBuilder, OpenApiContract
    │   │   ├── clients/      AuthClient, UsersClient, ProductsClient, CartClient, InvoicesClient, FavoritesClient, PostcodeClient
    │   │   └── models/       request/ and response/ records
    │   ├── data/             TestDataFactory, models/User, Address, RegistrationForm, RegistrationField
    │   └── utils/            ScreenshotUtil, BrowserDiagnostics, JsonUtil, JsonSchemaUtil
    └── test/
        ├── java/com/ahinsa/toolshop/
        │   ├── base/         BaseUiTest, BaseApiTest
        │   ├── ui/           UI test classes
        │   ├── api/          Auth, Users, Products, Cart, Invoices, Favorites and Contract tests
        │   ├── dataproviders/ AuthDataProvider, RegistrationDataProvider
        │   └── listeners/    ExtentReportListener
        └── resources/        config.properties.example, testdata/, schemas/, openapi/
```

---

## How to run

### Prerequisites

- JDK 21 or newer and Maven 3.9+ (the OpenAPI validator 3.0.0 is compiled for Java 21)
- Google Chrome and/or Microsoft Edge (Selenium Manager downloads the matching driver automatically)
- Node.js 16+ for the Postman collection

### Configure

Copy the example config. The real file is git-ignored.

```bash
cp src/test/resources/config.properties.example src/test/resources/config.properties
```

| Key | Example | Purpose |
|---|---|---|
| `base.url` | `https://practicesoftwaretesting.com` | Web UI under test |
| `api.base.url` | `https://api.practicesoftwaretesting.com` | REST API under test |
| `browser` | `chrome` or `edge` | Default browser when the suite does not set one |
| `headless` | `false` | `true` runs the browser without a window |

Any key can also be set as a system property (`-Dheadless=true`) or an environment variable (`HEADLESS=true`), in that order of priority. No credentials are needed.

### Run

```bash
mvn clean test-compile                                         # compile only
mvn test -Dsurefire.suiteXmlFiles=testng/smoke.xml              # smoke UI tests
mvn test -Dsurefire.suiteXmlFiles=testng/regression.xml         # full UI regression
mvn test -Dsurefire.suiteXmlFiles=testng/cross-browser.xml      # Chrome then Edge (sequential)
mvn test -Dsurefire.suiteXmlFiles=testng/api.xml                # API + contract tests
mvn test -Dsurefire.suiteXmlFiles=testng/smoke.xml -Dheadless=true   # any UI suite without a window

npm install                                                    # once: installs Newman
npm run test:postman                                           # Postman collection with Newman
```

On Windows PowerShell, quote each `-D` argument: `mvn test "-Dsurefire.suiteXmlFiles=testng/api.xml"`.

### Reports

- **ExtentReports:** `ExtentReports/TestReport.html`
- **Failure screenshots:** `screenshots/`. They are linked inside the report with relative paths, so the report still works after it is downloaded from CI.
- **Failure diagnostics:** every failed UI test also gets the browser console errors and any API calls that returned HTTP 400+, to tell a test bug from a site problem.
- **Newman:** `newman/toolshop-report.html` (HTML) and `newman/toolshop-junit.xml`. See [postman/README.md](postman/README.md).

### Screenshots

All from real runs on 14 Dec 2026.

**ExtentReports: smoke suite, earlier 16-test version (14 passed, 2 skipped)**

![ExtentReports test list](docs/images/extent-report.png)

**A known defect is reported as Skipped, with the link to its bug report**, and runs again as a normal check once the defect is fixed:

![Skipped test with known-defect message](docs/images/extent-skip-known-defect.png)

**A test that needs a person is skipped with instructions** (Google blocks automated sign-in):

![Skipped manual-assisted Google test](docs/images/extent-skip-manual-google.png)

**Newman HTML report: 18 requests, 0 failed, 2 skipped (known defects #18 and #19)**

![Newman report](docs/images/newman-report.png)

**GitHub Actions: API → UI → Postman**

![GitHub Actions run](docs/images/github-actions-run.png)

**The UI job reports openly why the UI suite was skipped on GitHub's runners**

![UI job warning: HTTP 403 from the web site](docs/images/github-actions-ui-warning.png)

---

## Continuous integration

[`.github/workflows/tests.yml`](.github/workflows/tests.yml) runs on every push and on demand:

1. **API tests:** Java 21 (Temurin), Maven cache, `testng/api.xml`.
2. **UI tests:** the regression suite in headless Chrome (`HEADLESS=true`), but only if the web site lets the runner in (see below).
3. **Postman:** `npm ci`, then Newman.

- **Order and load.** The jobs run one after another to keep load on the public site low. A later job still runs if an earlier one failed, so every run reports all three results. A newer push to the same branch cancels the older run.
- **Reports are always kept.** ExtentReports, screenshots, surefire results and Newman reports are uploaded as artifacts (kept 14 days), even when tests fail.
- **The web site blocks GitHub's runners.** practicesoftwaretesting.com answers **HTTP 403** to GitHub-hosted runners: the response headers show `server: cloudflare` and `cf-mitigated: challenge`, so Cloudflare's bot protection is serving a challenge page. The API host answers normally. In the first CI run all 53 UI tests timed out on an error page. The UI job now makes one request to the home page first. If the answer isn't 200, it skips the UI suite with a visible warning instead of failing, and the suite runs again automatically once the site lets the runner in. Until then, **the UI results in this README come from local runs**. The block is the site's choice, so the pipeline doesn't try to get around it.
- **No secrets needed.** CI copies `config.properties.example`, which holds only public URLs, and the tests register their own accounts.

---

## Known limitations

- **UI tests do not run in CI.** Cloudflare challenges GitHub-hosted runners (HTTP 403), so the UI results come from local runs. See [Continuous integration](#continuous-integration).
- **API coverage is partial:** 22 of 88 spec operations. Admin-only and out-of-scope operations are listed with reasons in [api-coverage.md](docs/api-coverage.md).
- **The Google sign-in test depends on a third-party redirect** (Toolshop's API → Google). In one Edge run the redirect did not happen within the 30-second wait; a rerun passed. Choosing a Google account stays manual, because Google blocks automated browsers.
- **The site is a shared public demo.** Its data can change and other users can affect it, for example the seeded `customer@` account was locked (HTTP 423) during the project. That is why every test registers its own throwaway account.
- **The demo site resets its data at irregular times.** Products are then recreated with new ids. A reset during an API run on 21 Dec 2026 caused a short burst of HTTP 500 errors and rejected product ids, and 5 of 38 tests failed. The creation time inside the product ids showed the reset happened mid-run; the next run passed.
- **Occasional network failures against the public site.** During this project a few single runs failed with no response from the server (a connection timeout, a page that did not load within the wait). Each one passed when rerun alone. They are reported as they happened, and timeouts were not raised to hide them. Random "header parser received no bytes" errors in the API tests were a different problem: they came from how the Java HTTP client handled connections the server had closed, and were fixed by using Rest Assured's Apache client.
- **The Jira project is not linked here.** The copies to read are the Markdown reports in [docs/bug-reports/](docs/bug-reports/).

---

## Project status

| # | Phase | Status |
|---|---|---|
| 1 | Test plan | ✅ Done |
| 2 | Test cases | ✅ Done (58 cases) |
| 3 | Defect reports | ✅ Done (27 reports, added to through later phases) |
| 4 | Framework skeleton | ✅ Done |
| 5 | UI core (config, driver, BasePage, reporting, smoke test) | ✅ Done |
| 6 | Page objects and UI tests | ✅ Done: login (including Google sign-in and forgot password), registration (including password strength), search and filters, product details, cart, guest checkout up to a placed order, account profile |
| 7 | Data-driven and cross-browser (Chrome, Edge) | ✅ Done: login, registration and password-strength data read from JSON; full UI suite on Chrome and Edge |
| 8 | Postman + Newman | ✅ Done: 18 requests, token chaining, 401/404/422 negatives, Newman with HTML and JUnit reports |
| 9 | API framework + OpenAPI contract tests | ✅ Done: 7 API clients, request chaining, JSON schemas, contract filter and contract tests, API coverage document |
| 10 | GitHub Actions CI | ✅ API and Postman jobs pass on GitHub; UI suite is skipped there because the site answers 403 to GitHub runners (runs locally) |
| 11 | README | ✅ Done |

---

## Documentation

- [Test plan](docs/test-plan.md): scope, approach, environments, entry/exit criteria, risks
- [Test cases](docs/test-cases.csv): designed with boundary value analysis, equivalence partitioning, state transition and use-case techniques
- [Bug reports](docs/bug-reports/README.md): 27 reports, plus issues checked and not reported
- [API coverage](docs/api-coverage.md): every OpenAPI operation and how it is tested
- [Postman collection](postman/README.md): what it covers and how to run it with Newman

---

## What I learned

I built this project with Claude Code as a pair programmer. It solved several of the problems below; these are the lessons I took from them and can explain.

- **CI catches what my own machine hides.** The OpenAPI validator library is compiled for Java 21. My local JDK 27 built it without complaint, but the first GitHub run failed to compile. Pinning the Java version in CI exposed the mismatch, and the project moved to Java 21.
- **Find the cause before changing code.** On GitHub all 53 UI tests failed. The browser console showed HTTP 403, and one `curl` request showed Cloudflare's `cf-mitigated: challenge` header. The site blocks cloud runners, so I skip the UI suite there with a visible warning instead of trying to get around the block.
- **Contract tests find bugs that status-code checks miss.** Checking every response against the OpenAPI spec found 6 API mismatches (#20, #21, #23, #24, #25, #27) that ordinary tests could miss: undocumented fields, nulls where the spec does not allow them, and a 201 where it documents 200.
- **Understand the app before automating it.** My order test first failed with HTTP 422. The bug was in my test data, not in the API: DevTools showed that the real checkout looks up the address from the postcode first. The test now follows the same flow.
- **A known defect should be visible, not disabled.** Tests for reported bugs skip only while the exact symptom is still there and link to the bug report. When the bug is fixed they run again as normal checks, which `enabled = false` would never do.
- **A passing rerun doesn't explain a failure.** API tests failed at random with "header parser received no bytes", and passed when rerun. The pattern was the clue: only POST and DELETE calls failed. The server was closing each connection, but Java's HTTP client sometimes reused it. Switching Rest Assured to its Apache client fixed the cause without adding retries.
