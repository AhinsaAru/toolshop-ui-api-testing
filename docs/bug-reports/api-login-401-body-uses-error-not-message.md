# Bug report: API POST /users/login 401 body is {"error": ...}, but the spec and other endpoints use {"message": ...}

## Summary

A failed login returns HTTP 401 with the body `{"error":"Unauthorized"}`. The OpenAPI spec says the login 401 response uses the shared `UnauthorizedResponse`, which has a `message` property. Other endpoints follow the spec: GET /users/me without a token returns `{"message":"Unauthorized"}`. A client that reads `message` gets nothing for a failed login.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (copy saved in src/test/resources/openapi/toolshop-openapi.json)
- Tools: Postman collection runner (Windows 11) and curl
- Found: 2026-12-14

## Preconditions

None. An unknown email shows the same body, so no real account is needed.

## Steps to reproduce

1. POST /users/login with body `{"email": "no.such.user.qa@example.com", "password": "Wrong@12345"}`.
2. Compare with GET /users/me sent without an Authorization header.

## Expected result

Both 401 responses match `UnauthorizedResponse` from the spec: `{"message": "Unauthorized"}`.

## Actual result

- POST /users/login returns 401 with `{"error":"Unauthorized"}`.
- GET /users/me returns 401 with `{"message":"Unauthorized"}`.

The status code is correct; only the body field name differs.

## Severity and priority

- Suggested severity: Low. Login is correctly refused, and the web UI shows its own message. Any client that displays `message` shows nothing.
- Suggested priority: Low. Subject to team triage.

## Reproducibility and evidence

- Postman run on 2026-12-14, "Login with wrong password" (existing throwaway user, wrong password): 401, test failed with "AssertionError: expected undefined to be a string".
- curl on 2026-12-14 with an unknown email: `{"error":"Unauthorized"}`, HTTP 401.

The Postman test "Error is in the message field (spec)" is now skipped while the body has `error` and no `message`.
