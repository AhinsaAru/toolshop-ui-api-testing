# API coverage – Toolshop API

Every operation in the OpenAPI spec (`src/test/resources/openapi/toolshop-openapi.json`, OpenAPI 3.2.0), with what tests it.

- **PM** = Postman collection (`postman/toolshop.postman_collection.json`, run with Newman)
- **RA** = Rest Assured tests (`src/test/java/com/ahinsa/toolshop/api`, suite `testng/api.xml`)
- **Contract** = `ContractTests`, which checks the response against the spec with no exceptions for known defects. Every other Rest Assured call is also checked by the `OpenApiValidationFilter` in `SpecBuilder`, which tolerates only the reported defects listed in `OpenApiContract`.
- `#nn` = bug report in [docs/bug-reports](bug-reports/README.md) found on that operation.

## Summary

- Operations in the spec: 88 (including 7 HTTP QUERY variants)
- Covered by at least one test: 21
- Not covered: 67. Each one has a reason below. 10 of them are in the project scope and marked **(gap)**: candidates for the next tests. The rest are admin features, the 7 QUERY variants, or features outside the project scope (the scope is registration, login, products, cart, checkout and account).

## Operations

| Tag | Method | Path | Positive | Negative | Contract | Not covered because |
|---|---|---|---|---|---|---|
| Brand | GET | `/brands` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Brand | POST | `/brands` | - | - | - | Admin only, out of scope |
| Brand | GET | `/brands/{brandId}` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Brand | PUT | `/brands/{brandId}` | - | - | - | Admin only, out of scope |
| Brand | DELETE | `/brands/{brandId}` | - | - | - | Admin only, out of scope |
| Brand | PATCH | `/brands/{brandId}` | - | - | - | Admin only, out of scope |
| Brand | GET | `/brands/search` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Brand | QUERY | `/brands/search` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Cart | POST | `/carts` | PM, RA | - | - |  |
| Cart | POST | `/carts/{id}` | PM, RA | - | - |  |
| Cart | GET | `/carts/{cartId}` | PM, RA | PM 404; RA 404 | #24 |  |
| Cart | DELETE | `/carts/{cartId}` | - | - | - | In scope, not automated yet (gap) |
| Cart | PUT | `/carts/{cartId}/product/quantity` | RA | - | - |  |
| Cart | DELETE | `/carts/{cartId}/product/{productId}` | RA | - | - |  |
| Category | GET | `/categories/tree` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Category | QUERY | `/categories/tree` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Category | GET | `/categories` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Category | POST | `/categories` | - | - | - | Admin only, out of scope |
| Category | GET | `/categories/tree/{categoryId}` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Category | GET | `/categories/search` | - | - | - | Public catalogue read; used indirectly by the product filters, not tested directly |
| Category | QUERY | `/categories/search` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Category | PUT | `/categories/{categoryId}` | - | - | - | Admin only, out of scope |
| Category | DELETE | `/categories/{categoryId}` | - | - | - | Admin only, out of scope |
| Category | PATCH | `/categories/{categoryId}` | - | - | - | Admin only, out of scope |
| Contact | GET | `/messages` | - | - | - | Contact form, out of scope |
| Contact | POST | `/messages` | - | - | - | Contact form, out of scope |
| Contact | POST | `/messages/{messageId}/attach-file` | - | - | - | Contact form, out of scope |
| Contact | GET | `/messages/{messageId}` | - | - | - | Contact form, out of scope |
| Contact | POST | `/messages/{messageId}/reply` | - | - | - | Contact form, out of scope |
| Contact | PUT | `/messages/{messageId}/status` | - | - | - | Contact form, out of scope |
| Favorite | GET | `/favorites` | PM, RA | RA 401 | - |  |
| Favorite | POST | `/favorites` | PM, RA | - | #18 |  |
| Favorite | GET | `/favorites/{favoriteId}` | RA (owner) | RA 404/403 other customer (skipped: #26) | - |  |
| Favorite | DELETE | `/favorites/{favoriteId}` | RA | - | - |  |
| Image | GET | `/images` | - | - | - | Out of scope |
| Invoice | GET | `/invoices` | PM, RA | PM 401; RA 401 | - |  |
| Invoice | POST | `/invoices` | RA (order flow) | - | - |  |
| Invoice | POST | `/invoices/guest` | - | - | - | Guest checkout; not API-tested (gap) |
| Invoice | GET | `/invoices/{invoiceId}` | RA (order flow) | - | - |  |
| Invoice | PUT | `/invoices/{invoiceId}` | - | - | - | Admin only, out of scope |
| Invoice | PATCH | `/invoices/{invoiceId}` | - | - | - | Admin only, out of scope |
| Invoice | GET | `/invoices/{invoice_number}/download-pdf` | - | - | - | In scope, not automated yet (gap) |
| Invoice | GET | `/invoices/{invoice_number}/download-pdf-status` | - | - | - | In scope, not automated yet (gap) |
| Invoice | PUT | `/invoices/{invoiceId}/status` | - | - | - | Admin only, out of scope |
| Invoice | GET | `/invoices/search` | - | - | - | In scope, not automated yet (gap) |
| Invoice | QUERY | `/invoices/search` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Payment | POST | `/payment/check` | - | - | - | Payment check is part of checkout UI, not separately tested |
| Postcode | GET | `/postcode-lookup` | RA (order flow setup) | - | - |  |
| Product | GET | `/products` | PM, RA (schema, price range, brand, sort asc/desc) | - | page |  |
| Product | POST | `/products` | - | - | - | Admin only, out of scope |
| Product | QUERY | `/products` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Product | GET | `/products/{productId}` | PM, RA (schema) | PM 404; RA 404 | #23 |  |
| Product | PUT | `/products/{productId}` | - | - | - | Admin only, out of scope |
| Product | DELETE | `/products/{productId}` | - | - | - | Admin only, out of scope |
| Product | PATCH | `/products/{productId}` | - | - | - | Admin only, out of scope |
| Product | GET | `/products/{productId}/related` | - | - | - | In scope, not automated yet (gap) |
| Product | GET | `/products/search` | PM, RA | - | - |  |
| Product | QUERY | `/products/search` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
| Product Spec | GET | `/products/{productId}/specs` | - | - | - | Out of scope |
| Product Spec | POST | `/products/{productId}/specs` | - | - | - | Out of scope |
| Product Spec | GET | `/products/{productId}/specs/{specId}` | - | - | - | Out of scope |
| Product Spec | PUT | `/products/{productId}/specs/{specId}` | - | - | - | Out of scope |
| Product Spec | DELETE | `/products/{productId}/specs/{specId}` | - | - | - | Out of scope |
| Product Spec | GET | `/product-specs/names` | - | - | - | Out of scope |
| Report | GET | `/reports/total-sales-per-country` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/top10-purchased-products` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/top10-best-selling-categories` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/total-sales-of-years` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/average-sales-per-month` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/average-sales-per-week` | - | - | - | Admin reports, out of scope |
| Report | GET | `/reports/customers-by-country` | - | - | - | Admin reports, out of scope |
| Stream | GET | `/sales-stream` | - | - | - | Server-Sent Events feed, out of scope |
| TOTP | POST | `/totp/setup` | - | - | - | Two-factor setup, out of scope |
| TOTP | POST | `/totp/verify` | - | - | - | Two-factor setup, out of scope |
| User | GET | `/users` | - | - | - | Admin only, out of scope |
| User | POST | `/users/register` | PM, RA | PM 422; RA 422, 422 malformed email (skipped: #22) | #20, #21 |  |
| User | POST | `/users/login` | PM, RA | PM 401; RA 401 | #19 |  |
| User | POST | `/users/forgot-password` | - | - | - | Covered by UI tests LOGIN-012/013 only, not API (gap) |
| User | POST | `/users/change-password` | RA (old password rejected, new one works) | - | - |  |
| User | GET | `/users/me` | PM, RA | PM 401; RA 401 | 401 body |  |
| User | GET | `/users/logout` | RA (token rejected afterwards) | - | - |  |
| User | GET | `/users/refresh` | - | - | - | In scope, not automated yet (gap) |
| User | GET | `/users/{userId}` | - | - | - | Admin only, out of scope |
| User | PUT | `/users/{userId}` | - | - | - | Profile update; not API-tested (gap) |
| User | DELETE | `/users/{userId}` | - | - | - | Admin only, out of scope |
| User | PATCH | `/users/{userId}` | - | - | - | Profile update; not API-tested (gap) |
| User | GET | `/users/search` | - | - | - | Admin only, out of scope |
| User | QUERY | `/users/search` | - | - | - | HTTP QUERY (OpenAPI 3.2 only; removed for the validator) |
