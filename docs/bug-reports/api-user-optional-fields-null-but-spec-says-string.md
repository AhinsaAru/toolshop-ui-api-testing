# Bug report: API user responses return null for optional fields (dob, address street/city/country), but the spec types them as string only

## Summary

The spec's UserRequest makes `address`, `phone` and `dob` optional. A user registered without them comes back with those fields set to `null`. The spec's UserResponse allows null for some of them (`phone`, `address.house_number`, `address.state`, `address.postal_code` are `["string", "null"]`). It does not allow null for `dob`, `address.street`, `address.city` or `address.country`, which are `"string"` only. Responses for such users therefore break the spec, and clients generated from it may fail on these nulls.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (components.schemas.UserRequest and UserResponse)
- Tools: Rest Assured with the Atlassian OpenAPI validation filter, and curl
- Found: 2026-12-14

## Preconditions

None.

## Steps to reproduce

1. POST /users/register with only the required fields: first_name, last_name, email, password.
2. Log in as that user, then GET /users/me.
3. Compare both responses with UserResponse in the spec.

## Expected result

The responses match the spec. Either the spec marks every optional field as nullable, as it already does for `phone`, or the API leaves out values it does not have.

## Actual result

- POST /users/register (201): `"address":{"street":null,"house_number":null,"city":null,"state":null,"country":null,"postal_code":null}`. The validator reports "null found, string expected" at `/address/street`, `/address/city` and `/address/country`.
- GET /users/me (200): the same three address messages, plus "null found, string expected" at `/dob`.

## Severity and priority

- Suggested severity: Low. The data is correct; the contract is inconsistent.
- Suggested priority: Low. It is a spec fix (add `"null"` to four types). Subject to team triage.

## Reproducibility and evidence

Seen on every registration and every GET /users/me in the Rest Assured runs of 2026-12-14, and in a curl response the same day. The validation filter accepts only these messages: "null found, string expected" at `/address/...` or `/dob`, on /users/register and /users/me. Any other contract error still fails the tests.
