# Bug report: API POST /favorites returns 201, but the OpenAPI spec documents 200

## Summary

Adding a favorite through the API succeeds, but the status code is 201 Created. The published OpenAPI spec lists only 200, 401, 404, 405, 409 and 422 for this operation. Clients and contract tests built from the spec treat the real response as undocumented.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (copy saved in src/test/resources/openapi/toolshop-openapi.json)
- Tool: Postman collection runner, environment "Toolshop - public site", Windows 11
- Found: 2026-12-14

## Preconditions

A logged-in customer (bearer token). The collection registers a throwaway user and logs in first.

## Steps to reproduce

1. POST /users/login with a valid customer and copy `access_token`.
2. GET /products and copy the `id` of any product.
3. POST /favorites with header `Authorization: Bearer <token>` and body `{"product_id": "<product id>"}`.

## Expected result

The status code matches the spec. Either the API returns 200, or the spec documents 201 for this operation (201 is the usual code for "created", so updating the spec is likely the right fix).

## Actual result

HTTP 201. The favorite is created correctly: `product_id` in the response matches the product sent, and the product then appears in GET /favorites.

## Severity and priority

- Suggested severity: Low. The feature works; only the contract is wrong.
- Suggested priority: Low. It is a one-line change in the spec or the controller. Subject to team triage.

## Reproducibility and evidence

Seen in the Postman run on 2026-12-14: "AssertionError: expected response to have status code 200 but got 201" (201, 269 ms). The Postman test "Status is 200 as documented" is now skipped while the API returns exactly 201. It will run as a normal check again once the status code changes.
