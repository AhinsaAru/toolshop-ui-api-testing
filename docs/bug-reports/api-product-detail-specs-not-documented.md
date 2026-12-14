# Bug report: API GET /products/{id} returns a "specs" array that the spec's ProductResponse does not document

## Summary

The product detail response contains a `specs` property: a list of technical specs (for example "Length: 200 mm"). The OpenAPI spec's `ProductResponse` does not list `specs`, although the spec already defines the matching `ProductSpecResponse` schema (used by GET /products/{productId}/specs). Clients built from the spec do not know the field exists.

Note: the spec does not set `additionalProperties: false`, so strictly by OpenAPI rules an extra field is allowed. This is a documentation gap rather than a broken contract. The project's contract validator is strict about undocumented fields on purpose, to catch API changes the spec has not caught up with.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (components.schemas.ProductResponse and ProductSpecResponse)
- Tools: Rest Assured with the Atlassian OpenAPI validation filter, and curl
- Found: 2026-12-14

## Preconditions

None. The endpoint is public.

## Steps to reproduce

1. GET /products and take any product `id`.
2. GET /products/{id}.
3. Compare the response properties with ProductResponse in the spec.

## Expected result

ProductResponse documents `specs`, for example as `"specs": {"type": "array", "items": {"$ref": "#/components/schemas/ProductSpecResponse"}}`. Alternatively, the detail does not return the field.

## Actual result

The response has the documented properties plus `specs`, for example:

```json
"specs":[{"id":"01M9SS2978C1TV3X4CP7HRT4W9","product_id":"01M9SS28ST6SDE1EHCGQBR7DYC","spec_name":"Handle Material","spec_value":"Bi-component","spec_unit":null},{"id":"01M9SS2978C1TV3X4CP7HRT4W7","product_id":"01M9SS28ST6SDE1EHCGQBR7DYC","spec_name":"Length","spec_value":"200","spec_unit":"mm"}, ...]
```

The validator reports "property 'specs' is not defined in the schema".

## Severity and priority

- Suggested severity: Low. The data is useful and correct; only the documentation is missing.
- Suggested priority: Low. It is a one-property spec addition. Subject to team triage.

## Reproducibility and evidence

Seen in the Rest Assured run (ProductsApiTests.productDetailMatchesListEntry) and with curl on 2026-12-14. The product list (GET /products) does not include `specs`; only the detail does. The validation filter accepts only this message on GET /products/{id}.
