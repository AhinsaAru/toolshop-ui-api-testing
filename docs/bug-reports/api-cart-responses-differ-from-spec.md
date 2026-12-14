# Bug report: API cart responses differ from the spec (GET /carts/{id} fields undocumented, quantity update returns "result" instead of "success")

## Summary

Two cart operations return bodies that do not match the OpenAPI spec:

1. **GET /carts/{cartId}**: the spec's `CartResponse` documents only `id`. The API also returns `additional_discount_percentage`, `lat`, `lng` and `cart_items` (the cart lines, each with its product). The spec's `CartItemResponse` schema is a copy titled "CartResponse" with only `id`, so the cart lines are not documented anywhere.
2. **PUT /carts/{cartId}/product/quantity**: the spec's shared `UpdateResponse` is `{"success": true}`. The API returns `{"result": ...}`, so the documented `success` field never appears.

Clients built from the spec cannot read the cart contents, and a client that checks `success` after a quantity update never finds it.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (components.schemas.CartResponse, CartItemResponse, components.responses.UpdateResponse)
- Tools: Rest Assured with the Atlassian OpenAPI validation filter (CartApiTests), and curl
- Found: 2026-12-14

## Preconditions

An in-stock product id from GET /products. Carts need no login.

## Steps to reproduce

1. POST /carts and note the returned `id`.
2. POST /carts/{id} with `{"product_id": "<product id>", "quantity": 1}`.
3. GET /carts/{id} and compare the body with CartResponse.
4. PUT /carts/{id}/product/quantity with `{"product_id": "<product id>", "quantity": 3}` and compare the body with UpdateResponse.

## Expected result

- CartResponse documents the cart fields, including `cart_items` with a real CartItemResponse schema.
- The quantity update returns `{"success": true}` as documented, or the spec documents `{"result": ...}`.

## Actual result

- GET /carts/{id} (200) returns, for example:

  ```json
  {"id":"01m9stzbn5krzc4x4xendnhtpp","additional_discount_percentage":null,"lat":null,"lng":null,"cart_items":[{"id":"01m9stzcj3fe3pb599ap14ac27","quantity":2,"discount_percentage":null,"cart_id":"01m9stzbn5krzc4x4xendnhtpp","product_id":"01M9SS28ST6SDE1EHCGQBR7DYC","product":{...}}]}
  ```

  The validator reports "property 'additional_discount_percentage' / 'lat' / 'lng' / 'cart_items' is not defined in the schema".
- PUT /carts/{id}/product/quantity (200): the validator reports "property 'result' is not defined in the schema".

## Severity and priority

- Suggested severity: Low. The cart works; the contract does not describe it.
- Suggested priority: Medium for the `success`/`result` mismatch, because a client following the spec misreads the outcome. Low for the undocumented fields. Subject to team triage.

## Reproducibility and evidence

Seen in every CartApiTests run on 2026-12-14 (3 of 3 tests that read or update a cart), and with curl the same day. The validation filter accepts only these exact property messages on these two operations. Any other contract error still fails.
