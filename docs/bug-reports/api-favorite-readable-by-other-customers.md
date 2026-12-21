# Bug report: API GET /favorites/{favoriteId} returns another customer's favorite

## Summary

A logged-in customer can read a favorite that belongs to another customer by sending its id to GET /favorites/{favoriteId}. The API checks that the caller is logged in, but not that the favorite is theirs. The response includes the owner's `user_id` and the `product_id` they saved. This is a broken object-level authorization problem (also called IDOR).

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (paths./favorites/{favoriteId}.get)
- Tools: Node.js script, one request at a time
- Found: 2026-12-21

## Preconditions

Two newly registered customers, A and B, each with their own token.

## Steps to reproduce

1. As customer A, POST /favorites with `{"product_id": "<in-stock product id>"}`. Note the returned favorite `id`.
2. As customer B, GET /favorites/{id} with that id and B's token.
3. Compare the `user_id` in the response with the ids of A and B.

## Expected result

Customer B cannot read the favorite. HTTP 404 `{"message":"Requested item not found"}`, as for an id that does not exist, or HTTP 403.

The spec documents 404 for a favorite that is not found, but does not say what happens when it belongs to someone else. The expectation is based on normal access control, on GET /favorites, which does not show A's favorite to B, and on GET /invoices/{invoiceId} in the same API, which returns 404 for another customer's invoice (checked 2026-12-21).

## Actual result

HTTP 200 with customer A's favorite:

```json
{"id":"01mabnffcbmqzhhn8svz7hwj2v","user_id":"01mabnfaa770c8k6gyqqfdsaar","product_id":"01MABNEZMEBX6PXMH3ZNGXHHWW"}
```

The `user_id` is customer A's. Customer B's id is `01mabnfcgkpm2fvz0vrkws9ppf`.

Comparison requests from the same run:

| Request | Result |
|---|---|
| Customer A reads the favorite | 200 (correct) |
| Customer B reads the favorite | **200 (defect)** |
| No token | 401 (correct) |
| Customer B: GET /favorites | 200 with an empty list (correct) |
| Customer B: an id that does not exist | 404 (correct) |

## Severity and priority

- Suggested severity: Medium. One customer's data is visible to another, but it is limited to a user id and a product id, and the caller must know the favorite's id. The ids are long and not simple counters, so guessing one is unlikely.
- Suggested priority: High. It is an access-control failure, and other endpoints that load a record by id should be checked for the same problem (GET /invoices/{invoiceId} was checked and is protected). Subject to team triage.

## Reproducibility and evidence

Reproduced 2 of 2 times on 2026-12-21, each time with two new customers. The responses above are from the second run. Only reading was tested: whether customer B can also delete the favorite was not checked.
