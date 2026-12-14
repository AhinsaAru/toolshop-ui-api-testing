# Bug report: API POST /users/register accepts an email address without "@"

## Summary

The registration endpoint creates an account when the email has no "@" (for example `qa-invalid-email-20261214a`). The OpenAPI spec defines `email` with `format: email`. The API returns 201 and stores the invalid address. Such an account cannot receive mail (for example password resets), and it shows the server does not validate the email format.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (UserRequest.email, `format: email`)
- Tools: curl, and the Rest Assured test UsersApiTests.registrationWithMalformedEmailIsRejected
- Found: 2026-12-14

## Preconditions

None.

## Steps to reproduce

1. POST /users/register with body:
   `{"first_name":"Qa","last_name":"Tester","email":"qa-invalid-email-20261214a","password":"<valid password: 8+ chars, upper, lower, number, symbol>"}`

## Expected result

HTTP 422 with a validation error for `email`, as for the other invalid fields (for example `"password": ["The password field must be at least 8 characters.", ...]`).

## Actual result

HTTP 201. The user is created:

```json
{"first_name":"Qa","last_name":"Tester","email":"qa-invalid-email-20261214a","id":"01m9stec9phz1gv9ra8pkas1qj","created_at":"2026-12-14 08:24:26","address":{...}}
```

An earlier request with several invalid fields (`"email":"not-an-email"` plus empty names and the password "short") returned 422 errors for first_name, last_name and password, and none for email.

## Severity and priority

- Suggested severity: Medium. Invalid data is stored, and the account cannot use email-based features such as password reset.
- Suggested priority: Medium. Server-side validation must not depend on the web form's checks, because any API client can skip them. Subject to team triage.

## Reproducibility and evidence

Reproduced with curl on 2026-12-14 (one request, response above). The automated test is skipped while the API still returns 201 for an email without "@". It becomes a normal check once the API returns 422.
