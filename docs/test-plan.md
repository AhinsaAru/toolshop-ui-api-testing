# Toolshop UI and API Test Plan

## Purpose

Define a practical, low-risk test approach for the Toolshop Sprint 5 web application and REST API as a QA portfolio project. The plan covers manual exploration first, followed by independent UI and API automation. It does not report test execution results.

## Scope

### In scope

- Registration and login.
- Product search, filters, and product details.
- Cart and checkout.
- Account management: profile, invoices, and favorites.
- UI testing on Chrome and Edge.
- REST API testing against the public Toolshop API, including positive, negative, and contract checks based on the published API documentation.
- Manual defect hunting on the deliberately buggy version only.

### Out of scope

- Load or stress testing of the public site or API.
- Testing mobile behavior without defined mobile requirements.
- Automation against the deliberately buggy version.
- Testing external payment or other third-party systems.

## Test approach

1. Review the available application, API documentation, and OpenAPI contract before defining detailed cases. Confirm the intended automation target before writing automated tests.
2. Explore the in-scope user journeys manually. Record reproducible observations and evidence; report only verified defects.
3. Design cases using equivalence partitioning and boundary value analysis where applicable. Keep test cases independent and identify suitable automation candidates.
4. Automate UI flows with Java 17, Maven, Selenium WebDriver 4, and TestNG. Use page objects and components; keep assertions in tests.
5. Automate API flows with Rest Assured clients and validate responses against the available OpenAPI contract. Tests use client methods rather than raw request chains.
6. Run UI and API tests as separate suites. Keep public service traffic low; do not run parallel stress tests or repetitive high-volume requests.
7. Record execution evidence, failures, environment details, and reproducible defects without inferring results from expected behavior.

## Test environment

| Target | Environment |
| --- | --- |
| Web application | `https://practicesoftwaretesting.com` |
| REST API | `https://api.practicesoftwaretesting.com` |
| API documentation | `https://api.practicesoftwaretesting.com/api/documentation` |
| Browsers | Chrome and Edge |
| Automation runtime | Java 17 and Maven; Selenium Manager for browser driver management |

Use the application's test accounts only for appropriate test activity. Keep credentials outside source control, supplied through local configuration or environment variables. Prefer controlled, identifiable test data and clean it up when the application supports safe cleanup.

## Entry criteria

- The target application and API are reachable and the intended test environment is confirmed.
- The scope and test approach in this plan are accepted.
- Relevant API documentation and the OpenAPI contract are available for review before API cases are written.
- Required browser, Java, and Maven installations are available for automation work.
- Test accounts and any required configuration are available without committing credentials.
- Test data and any cleanup method needed for state-changing flows are understood.

## Exit criteria

- Planned in-scope test cases have been executed, or remaining cases have a documented reason they could not be run.
- Each failure has been reviewed and classified as a reproducible defect, test issue, or environment issue.
- Verified defects include clear reproduction steps and supporting evidence; no unverified outcomes are reported.
- Execution results, environment, and limitations are recorded for the run.
- No unresolved blocker prevents reporting the actual test outcome.

## Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| The public environment may change or become unavailable. | Record the environment and time of execution; distinguish environment failures from product defects and retry only when appropriate. |
| Shared test data or state-changing flows may affect later runs. | Use designated test accounts, create identifiable data, avoid relying on another test's state, and clean up where safe and supported. |
| Repeated or concurrent requests could burden a public service. | Keep runs low-volume and sequential where appropriate; do not perform load or stress testing. |
| The application and API contract may differ. | Validate behavior against the published contract and record confirmed mismatches as defects rather than silently adjusting expectations. |
| Credentials could be exposed in source control or reports. | Read credentials from local configuration, environment variables, or CI secrets; do not commit them or include them in evidence. |
| Browser behavior may differ between Chrome and Edge. | Execute the agreed UI coverage in both browsers and record browser-specific failures with version and reproduction details. |

## Deliverables

- This test plan.
- Reviewed test cases, including named test-design techniques and automation candidates.
- UI and API automated test suites and their execution reports.
- Reproducible defect reports with supporting evidence.
- API coverage and contract-validation status based on the actual OpenAPI document.

## Assumptions and constraints

- The public Toolshop URLs are the targets for this plan; no separate staging URL was provided.
- Chrome and Edge are the agreed browser targets for this plan.
- The existing README currently describes a Playwright/TypeScript project, while this project plan follows the Java/Selenium stack specified in `CLAUDE.md`. The README has not been changed.
- No test execution results, pass rates, defect counts, or coverage figures are asserted here.
