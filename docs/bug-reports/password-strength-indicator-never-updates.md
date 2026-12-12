# Bug report: Password strength label lags one keystroke behind the typed password

## Summary

On the registration page, the password strength indicator (Weak / Moderate / Strong / Very Strong / Excellent) does not match the password currently in the field. It shows the strength of the password as it was one keystroke earlier.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/register
- Browser: _<browser and version>_, Windows 11
- Found: 2026-12-12

## Preconditions

Not logged in; registration page open.

## Steps to reproduce

1. Click in the Password field.
2. Type `a`, then `B`, then `1`, then `!`, one character at a time, and look at the highlighted strength label after each key.

## Expected result

After each key the label matches the current value. The rules count length of at least 8, a lowercase letter, an uppercase letter, a number and a symbol:

| Value in field | Expected label |
|---|---|
| `a` | Weak |
| `aB` | Moderate |
| `aB1` | Strong |
| `aB1!` | Very Strong |

## Actual result

The label is always one keystroke behind: it shows the strength of the previous value, not the current one.

_<Optional: fill in the label you saw after each key, e.g. "a: none, aB: Weak, ...">_

## Severity and priority

- Suggested severity: Low. The feedback is wrong while typing, but registration itself still works and the form validation is correct.
- Suggested priority: Medium. The bug is visible to every new user on every keystroke. Subject to team triage.

## Reproducibility and evidence

Reproduced _<X of Y>_ times.

Screenshot or screen recording: _<to add>_
