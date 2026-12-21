# Bug report: Forgot Password shows the raw text "page.forgot-password.confirm" instead of a confirmation message

## Summary

On the standard site, after a user submits the Forgot Password form, the confirmation box shows the untranslated key `page.forgot-password.confirm` instead of a readable message. The request does succeed: the password is changed to `welcome02` (the documented demo behaviour). However, the user is not told that their password was changed, or what to do next.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/forgot-password
- API: `POST /users/forgot-password`. The Swagger description says: "Request a new password, it actually sets the password to `welcome02`".
- Browser: Google Chrome 159.0.8154.113 (re-check on 2026-12-21), Windows 11
- Found: 2026-12-12

## Preconditions

- Not logged in.
- A registered customer account whose password is `welcome01`.

## Steps to reproduce

1. Open https://practicesoftwaretesting.com/auth/login.
2. Click "Forgot your Password?".
3. Enter the registered email address.
4. Click "Set New Password".
5. Read the message shown below the button.
6. Log in with the old password `welcome01`, then with `welcome02`.

## Expected result

- Step 5: a readable confirmation message in the page language that tells the user what happened. For example, that the password was reset, or that reset instructions were sent.
- Step 6: matches the documented demo behaviour. The old password fails and `welcome02` works.

## Actual result

- Step 5: the green box shows `page.forgot-password.confirm`, a translation key rather than text.
- Step 6: as expected. `welcome01` fails and `welcome02` works. So the reset worked, but the user was not told about it.

## Notes

- **Not a defect:** the page has no "new password" field and sends no reset link. The API spec documents that this demo sets the password to `welcome02`, so that part is intended.
- Impact: a real user would not know their old password stopped working, or which password to use now.

## Severity and priority

- Suggested severity: Medium. The user's password changes without any readable notice, which effectively locks them out.
- Suggested priority: Medium. The fix is likely small (a missing translation entry). Subject to team triage.

## Reproducibility and evidence

Re-checked 2026-12-21 in Google Chrome 159.0.8154.113 (headless, Selenium): reproduced 3 of 3 times, each in a new browser with a newly registered account. The re-check covered steps 1-5, not the logins in step 6.

![Forgot Password page showing page.forgot-password.confirm in the green box](./forgot-password-raw-translation-key.png)
