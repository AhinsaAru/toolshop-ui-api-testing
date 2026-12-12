# Bug report: Submitting an empty login form shows "Invalid email or password" instead of required-field errors

## Summary

On the with-bugs version, clicking "Login" with both fields empty shows the generic message "Invalid email or password" instead of field-level required messages.

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/auth/login
- Comparison: Standard site at https://practicesoftwaretesting.com/auth/login
- Browser: Chrome 158.0.8127.108 (headless, 1400x1000), Windows 11
- Found: 2026-12-11

## Preconditions

Not logged in.

## Steps to reproduce

1. Open https://with-bugs.practicesoftwaretesting.com/#/auth/login.
2. Leave E-mail and Password empty.
3. Click "Login".

## Expected result

Field-level messages "Email is required" and "Password is required" appear, and no login request is sent. This is what the standard site shows.

## Actual result

Only the banner "Invalid email or password" appears. No required-field messages are shown.

## Severity and priority

- Suggested severity: Low. Validation feedback is misleading, but no functional loss.
- Suggested priority: Low, subject to team triage.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Empty login form shows a generic error](./login-empty-generic-error.png)
