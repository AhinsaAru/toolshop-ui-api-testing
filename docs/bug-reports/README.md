# Bug reports – Toolshop v5.0

Reports 1-12 were found on the deliberately buggy site https://with-bugs.practicesoftwaretesting.com, each compared against the standard site https://practicesoftwaretesting.com. Reports 13-17 were found on the standard site itself, 18-19 by the Postman collection, 22 by a Rest Assured negative test, 20, 21, 23-25 and 27 by the Rest Assured contract filter, and 26 while checking an endpoint before automating it, all against the standard API and its OpenAPI spec. Every report has steps, expected vs actual results, severity and priority, ready to copy into Jira; UI reports also have a screenshot.

| # | Report | Area | Severity | Priority |
|---|---|---|---|---|
| 1 | [Sort options apply the opposite order](sort-order-reversed.md) | Search and filters | Medium | High |
| 2 | [Quantity "+" button does not increase the quantity](quantity-increase-no-effect.md) | Product details | Medium | High |
| 3 | [Cart line total always shows $00.00](cart-line-total-zero.md) | Cart | Medium | High |
| 4 | ["Home" navigation link opens the Contact page](home-link-opens-contact.md) | Navigation | Medium | Medium |
| 5 | [Categories menu item "Chainsaws" opens a 404 page](categories-menu-chainsaws-404.md) | Navigation | Medium | Medium |
| 6 | [Categories menu shows an "UNDEFINED" item](categories-menu-undefined.md) | Navigation | Low | Medium |
| 7 | [Empty login form shows a generic error](login-empty-fields-generic-error.md) | Login | Low | Low |
| 8 | [Brand filter shows placeholder names](brand-filter-placeholder-names.md) | Search and filters | Low | Low |
| 9 | [Logo, search icon and a product image fail to load](broken-images.md) | Home page | Low | Low |
| 10 | [Search button label typo "Serch"](search-button-typo.md) | Home page | Low | Low |
| 11 | [Sort heading typo "Sorth"](sort-heading-typo.md) | Home page | Low | Low |
| 12 | [Contact navigation label typo "Contakt"](contact-navigation-typo.md) | Navigation | Low | Low |
| 13 | [Google sign-in shows raw "Duplicate Entry" for an already-registered email](google-signin-duplicate-entry.md) (standard site) | Login | Medium | Medium |
| 14 | [Forgot Password shows raw text "page.forgot-password.confirm"](forgot-password-raw-translation-key.md) (standard site) | Login | Medium | Medium |
| 15 | [Password strength indicator never highlights a level](password-strength-indicator-never-updates.md) (standard site) | Registration | Low | Medium |
| 16 | [Password strength shows "Very Strong" for a 4-character password](password-strength-ignores-minimum-length.md) (standard site) | Registration | Low | Low |
| 17 | [Password error says "minimal 6 characters" while the rule is 8](password-min-length-message-says-6.md) (standard site) | Registration | Low | Low |
| 18 | [API POST /favorites returns 201, spec documents 200](api-favorites-post-returns-201-spec-says-200.md) (standard API) | API contract | Low | Low |
| 19 | [API login 401 body uses "error" instead of "message"](api-login-401-body-uses-error-not-message.md) (standard API) | API contract | Low | Low |
| 20 | [API user optional fields (dob, address) are null, spec types them as string](api-user-optional-fields-null-but-spec-says-string.md) (standard API) | API contract | Low | Low |
| 21 | [API 422 field-error body is not documented in the spec](api-422-body-not-documented.md) (standard API) | API contract | Low | Low |
| 22 | [API registration accepts an email without "@"](api-register-accepts-email-without-at-sign.md) (standard API) | Registration (API) | Medium | Medium |
| 23 | [API product detail returns an undocumented "specs" array](api-product-detail-specs-not-documented.md) (standard API) | API contract | Low | Low |
| 24 | [API cart responses differ from the spec (undocumented cart fields, "result" instead of "success")](api-cart-responses-differ-from-spec.md) (standard API) | API contract | Low | Medium |
| 25 | [API invoices differ from the spec (201, nulls in non-nullable fields, undocumented fields and address rule)](api-invoice-responses-differ-from-spec.md) (standard API) | API contract | Low | Medium |
| 26 | [API lets a customer read another customer's favorite](api-favorite-readable-by-other-customers.md) (standard API) | Favorites (API) | Medium | High |
| 27 | [API products can have a null "co2_rating", spec types it as string](api-product-co2-rating-null-but-spec-says-string.md) (standard API) | API contract | Low | Low |

**Severity** is the impact on the user. **Priority** is a suggested fix order. Both are subject to team triage.

## Checked and not reported

These looked wrong at first but did not hold up on a careful recheck:

- **Eco-friendly filter has no effect.** All 9 products on page 1 are already eco-friendly, so an unchanged list is correct.
- **Valid login rejected.** It failed once, then worked in a fresh session, and the API accepted the same credentials (HTTP 200). Not reproducible.
- **"Oeps, something went wrong." after Add to cart.** Seen once, then not again in later attempts. Not reproducible yet; watch for it during manual testing.
- **Pagination missing.** Pagination is present ("Previous 1 2 3 Next").
- **Registration address lookup fills a "wrong" address, the same one for every house number.** The API spec says `GET /postcode-lookup` uses a faker driver by default, so the addresses are generated test data. Three calls showed the street, city and state depend only on the postcode (1234AB with house number 12 or 99 gives the same street; 5678CD gives a different one), the same way real postcode lookups work. Working as designed.
