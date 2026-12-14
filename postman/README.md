# Postman collection – Toolshop API

`toolshop.postman_collection.json` started as a Postman import of the OpenAPI spec (`src/test/resources/openapi/toolshop-openapi.json`). It was then trimmed to the project scope and given tests. `toolshop.postman_environment.json` holds `baseUrl` and the variables the requests fill in at run time.

## What it covers

18 requests in 5 folders. They must run in order, because later requests use values that earlier ones save.

| Folder | Requests | What is checked |
|---|---|---|
| 1 Auth | Register throwaway user, Login and save token, Get current user | 201/200, user id and email, token saved to `{{token}}`, password never returned |
| 2 Products | List, Get by id, Search `q=pliers` | Fields and types, saves `{{productId}}`, every result matches the search |
| 3 Cart | Create cart, Add product, Get cart | Request chaining through `{{cartId}}` |
| 4 Account | Invoices, Add favorite, List favorites | Bearer auth, the new favorite appears in the list |
| 5 Negatives | Wrong password, no token (×2), unknown product, unknown cart, invalid registration | 401, 404, 422 and error bodies |

Every request also checks that the response is JSON and arrives within `maxResponseTimeMs`.

## Design choices

- **No shared credentials.** Each run registers a new `qa.postman.<timestamp>@example.com` user with a generated password, so no password or token is stored in the repo. `token` and `userPassword` are secret-type variables and start empty.
- **Known defects are skipped only while they still occur.** Two tests skip while the exact known symptom is present. Once the API or the spec is fixed, they run as normal checks again:
  - [#18 POST /favorites returns 201, spec says 200](../docs/bug-reports/api-favorites-post-returns-201-spec-says-200.md)
  - [#19 login 401 body uses "error", not "message"](../docs/bug-reports/api-login-401-body-uses-error-not-message.md)
- **Response time is a guard against hangs, not a performance test.** The limit is 3000 ms in the Postman app. Newman uses 8000 ms (`--env-var maxResponseTimeMs=8000`), because each Newman request pays its own DNS, TCP and TLS setup: one timed request spent 2.4 s on setup and 0.25 s on the server.
- **Low load.** One iteration of 18 requests. The wrong-password login runs once, only against the throwaway user, because the spec documents 423 (account locked) after repeated failures.

## Run in the Postman app

1. Import both JSON files.
2. Select the environment **Toolshop - public site** in the top-right dropdown.
3. Collection → **Run collection**, with 1 iteration.

## Run with Newman (command line / CI)

Requires Node.js 16 or later. Newman versions are pinned in `package.json`: newman 6.2.3 and newman-reporter-htmlextra 1.23.1.

```powershell
npm install
npm run test:postman
```

The script runs:

```text
newman run postman/toolshop.postman_collection.json -e postman/toolshop.postman_environment.json --env-var maxResponseTimeMs=8000 --timeout-request 30000 --reporters cli,htmlextra,junit --reporter-htmlextra-export newman/toolshop-report.html --reporter-junit-export newman/toolshop-junit.xml
```

Reports are written to `newman/`, which is git-ignored:

- `toolshop-report.html`: a readable HTML report.
- `toolshop-junit.xml`: for CI test summaries.

The exit code is non-zero if any assertion fails.

## Result

Newman run on 2026-12-14: 18 requests, 85 assertions, 0 failed, 2 skipped (known defects #18 and #19), average response time 830 ms.
