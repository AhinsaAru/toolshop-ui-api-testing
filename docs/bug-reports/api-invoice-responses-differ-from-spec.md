# Bug report: API invoices differ from the spec (POST /invoices returns 201, null values in non-nullable fields, undocumented fields, undocumented address rule)

## Summary

Placing an order through POST /invoices works, but the contract does not match the OpenAPI spec in four ways:

1. **Status code**: the API returns 201; the spec documents only 200 (plus 401/404/405/422).
2. **Nulls in non-nullable fields**: `additional_discount_percentage` (number), `status_message` (string), and in each invoice line `discount_percentage` and `discounted_price` (number) are `null`. The spec's InvoiceResponse and InvoiceLineResponse types do not allow null.
3. **Undocumented fields**: `eco_discount_percentage`, `eco_discount_amount` and (in GET /invoices/{id}) `payment` are returned but are not in InvoiceResponse.
4. **Undocumented business rule**: the billing city must belong to the billing country according to the postcode lookup, otherwise the API returns 422 "The billing_country does not match the entered address. The city does not belong to the selected country." The spec only says `billing_country` is a string.

The guest order endpoint, POST /invoices/guest, also returns 201, a null `additional_discount_percentage` and the undocumented eco discount fields (added 2026-12-21). The address rule was not checked there.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (paths./invoices.post, components.schemas.InvoiceRequest and InvoiceResponse)
- Tools: Python script and Rest Assured (InvoicesApiTests); the real response was checked offline with the Atlassian OpenAPI validator
- Found: 2026-12-14

## Preconditions

A logged-in customer and a cart that contains an in-stock product.

## Steps to reproduce

1. GET /postcode-lookup?country=NL&postcode=1234AB&house_number=12. Returned `{"street":"Gerritsenstraat","house_number":"12","city":"Oosthuizen","state":"Groningen","country":"NL","postcode":"1234AB"}`.
2. POST /invoices with that street, city, state, country and postcode, `"payment_method":"cash-on-delivery"`, `"payment_details":{}` and the cart id.
3. Compare the status and body with the spec.
4. Repeat step 2 with `"billing_city":"Amsterdam","billing_state":"Noord-Holland","billing_country":"NL"`.

## Expected result

- Status and body match InvoiceResponse as documented, or the spec documents 201, the nullable discount and the eco discount fields.
- The spec documents the address rule for billing fields, so clients know they must match the postcode lookup.

## Actual result

- Step 2: HTTP 201, with body (abridged): `{"billing_street":"Gerritsenstraat", ..., "invoice_number":"INV-2026000041", "subtotal":24.02, "total":24.02, "additional_discount_percentage":null, "additional_discount_amount":0, "eco_discount_percentage":0, "eco_discount_amount":0}`. The validator reports "Response status 201 not defined for path '/invoices'". Validating the same body as a documented 200 reports "null found, number expected" at `/additional_discount_percentage`, and "property 'eco_discount_percentage' / 'eco_discount_amount' is not defined in the schema".
- GET /invoices/{id} for the new invoice (200, Rest Assured run on 2026-12-14): the validator reports "null found, string expected" at `/status_message`; "null found, number expected" at `/additional_discount_percentage`, `/invoicelines/0/discount_percentage` and `/invoicelines/0/discounted_price`; and "property 'payment' / 'eco_discount_percentage' / 'eco_discount_amount' is not defined in the schema".
- Step 4: HTTP 422 with the billing_country message above.
- The web checkout also returned 201 for POST invoices (Chrome DevTools, 2026-12-14).
- POST /invoices/guest with the step 2 body plus `guest_email`, `guest_first_name` and `guest_last_name`, and no token (2026-12-21): HTTP 201, while the spec documents only 200 and 422. The body has `"additional_discount_percentage":null` and the undocumented `eco_discount_percentage` and `eco_discount_amount`.

## Severity and priority

- Suggested severity: Low. Orders are placed correctly; the contract is wrong.
- Suggested priority: Medium. Placing an order is the most important flow, and a client built from the spec cannot pass the undocumented address rule. Subject to team triage.

## Reproducibility and evidence

Reproduced on 2026-12-14 with a script (the 422 twice, then a successful order), and in the web checkout. The validation filter accepts only these messages on /invoices paths. Any other contract error still fails the tests.
