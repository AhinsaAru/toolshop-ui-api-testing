# Bug report: API 422 responses return field errors, but the spec documents no body for 422

## Summary

When validation fails, the API returns HTTP 422 with a useful JSON body that lists the errors for each field. The spec's shared `UnprocessableEntityResponse`, used by every 422, has only a description and no content. Clients cannot know the error format from the spec, and a contract validator reports the body as unexpected.

## Environment

- Application: Practice Software Testing - Toolshop API (standard version)
- Base URL: https://api.practicesoftwaretesting.com
- Spec: /api/documentation (components.responses.UnprocessableEntityResponse)
- Tools: Rest Assured with the Atlassian OpenAPI validation filter, and curl
- Found: 2026-12-14

## Preconditions

None.

## Steps to reproduce

1. POST /users/register with body `{"first_name":"","last_name":"","email":"not-an-email","password":"short"}`.
2. Compare the response with `UnprocessableEntityResponse` in the spec.

## Expected result

The spec documents the 422 body, for example an object whose keys are field names and whose values are lists of messages.

## Actual result

HTTP 422 with:

```json
{"first_name":["The first name field is required."],"last_name":["The last name field is required."],"password":["The password field must be at least 8 characters.","The password field must contain at least one uppercase and one lowercase letter.","The password field must contain at least one symbol.","The password field must contain at least one number."]}
```

The validator reports "No response body is expected but one was found." The spec component has only `"description": "Returns when the server was not able to process the content"`.

## Severity and priority

- Suggested severity: Low. The behaviour is good; the documentation is missing.
- Suggested priority: Low. Subject to team triage.

## Reproducibility and evidence

Seen with curl and in the Rest Assured run on 2026-12-14. The validation filter accepts this one message for any 422, because every 422 uses the same shared spec component.

(This response is also the evidence for report #22: it has no `email` error, although "not-an-email" is not a valid address.)
