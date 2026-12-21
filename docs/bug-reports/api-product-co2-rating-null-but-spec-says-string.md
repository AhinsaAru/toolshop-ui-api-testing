# Bug report: API products can have a null "co2_rating", but the spec types it as string

## Summary

GET /products and GET /products/{productId} return `"co2_rating": null` for products that have no CO2 rating. The OpenAPI spec defines `co2_rating` as a string and does not allow null. A client built from the spec can fail when it reads such a product.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (components.schemas.ProductResponse.co2_rating, `"type": "string"`)
- Tools: Rest Assured with the Atlassian OpenAPI validation filter (ProductsApiTests), and a Node.js script
- Found: 2026-12-21

## Preconditions

The catalog contains at least one product without a CO2 rating. The products in the evidence were added to the shared demo site by another user; they disappear when the demo data is reset.

## Steps to reproduce

1. GET /products?sort=price,desc.
2. Find a product whose `co2_rating` is null and note its `id`.
3. GET /products/{id} and compare `co2_rating` with ProductResponse in the spec.

## Expected result

`co2_rating` is always a string, as documented. If a product may have no rating, the spec allows null.

## Actual result

- GET /products?sort=price,desc (200): 9 of the 9 products on the first page had `"co2_rating": null`.
- GET /products/{id} (200) for one of them (abridged):

```json
{"id":"01mabqcc0www1bvhnmyp55bb4d","name":"qa-rmxwxxxho qagxisfvadvq Licensed Marble Chair","price":495.19,"co2_rating":null}
```

The validator reports "null found, string expected" at `/data/2/co2_rating` for the ascending sort.

## Severity and priority

- Suggested severity: Low. The products are shown and sorted correctly; only the contract is wrong.
- Suggested priority: Low. Subject to team triage.

## Reproducibility and evidence

Seen in every request while these products existed on 2026-12-21. How they were created was not observed; POST /products was not tested, because it would add data to the shared site. The validation filter accepts only this message for this field in GET /products responses. Any other contract error still fails the tests.
