# Bug report: Registration rejects a 7-character password with "Password must be minimal 6 characters long."

## Summary

On the registration page, the password rule is "at least 8 characters" (the hint says so and the form enforces it), but the error message for a too-short password says the minimum is 6. A user who follows the message and enters 6 or 7 characters is rejected again.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/register
- Browser: Google Chrome 159.0.8154.113 (re-check on 2026-12-21), Windows 11. Also seen in the automated REG-004 run (Chrome, Selenium).
- Found: 2026-12-12

## Preconditions

Not logged in; registration page open.

## Steps to reproduce

1. Fill every field with valid data, except Password.
2. Enter the 7-character password `Qa$1234` (uppercase, lowercase, number, symbol; one character short of 8).
3. Click "Register".

## Expected result

Registration is refused, and the message states the real rule, for example "Password must be minimal 8 characters long.", matching the hint "Be at least 8 characters long".

## Actual result

Registration is refused (correct), but the message says "Password must be minimal 6 characters long."

## Notes

- The page's code checks `minLength(8)`; the English text file has `fields.password.errors.minlength = "Password must be minimal 6 characters long."`. Only the message text is wrong, not the rule.
- The automated test REG-004 (registration-negative.json) already confirms that a 7-character password is rejected. It does not check the wording because of this defect.

## Severity and priority

- Suggested severity: Low. No invalid data is accepted, but the message gives the user a wrong rule.
- Suggested priority: Low. It is a one-line text fix. Subject to team triage.

## Reproducibility and evidence

Re-checked 2026-12-21 in Google Chrome 159.0.8154.113 (headless, Selenium): reproduced 3 of 3 times, each in a new browser. The automated REG-004 check passes on every run (7 characters rejected).

![Registration form with a 7-character password and the message "Password must be minimal 6 characters long."](./password-min-length-message-says-6.png)
