# Bug report: Password strength shows "Very Strong" for a 4-character password that the form rejects

## Summary

On the registration page, the strength indicator rates `aB1!` (4 characters) as "Very Strong". The form's own rule says a password must be at least 8 characters long, so the indicator praises a password that cannot be used.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/register
- Browser: Google Chrome 159.0.8154.113 (re-check on 2026-12-21), Windows 11
- Found: 2026-12-12

## Preconditions

Not logged in; registration page open.

## Steps to reproduce

1. Type `aB1!` in the Password field.
2. Look at the highlighted strength label.

## Expected result

A password that breaks the "at least 8 characters" rule is never rated above the lowest level, or the indicator makes it clear that the password is not yet valid.

## Actual result

The label shows "Very Strong" (4 of 5 levels). The hint list above it still says "Be at least 8 characters long".

## Notes

- From the page's code, the indicator counts how many of five rules the password meets (length of at least 8, lowercase, uppercase, number, symbol). Length is only one of the five, so a short password that has the four character types scores 4 = "Very Strong".
- This is a separate defect from the indicator not updating at all (see password-strength-indicator-never-updates.md). While that bug exists, this one cannot be seen on screen; it was observed once manually and follows from the page's code.

## Severity and priority

- Suggested severity: Low. Submitting the form still rejects the short password, so no invalid data is saved, but the feedback is misleading.
- Suggested priority: Low, subject to team triage.

## Reproducibility and evidence

Observed once manually (2026-12-12). Re-checked 2026-12-21 in Google Chrome 159.0.8154.113 (headless, Selenium): 0 of 3 times. No label was highlighted for `aB1!`, because the indicator does not update at all (see password-strength-indicator-never-updates.md). Test this again once that bug is fixed.

No screenshot: the label cannot be shown on screen while that bug exists.
