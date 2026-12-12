# Bug report: "Sign in with Google" shows a raw "Duplicate Entry" error when the Google email is already registered

## Summary

On the standard site, a user whose Google email already has a Toolshop account (created through the normal registration form) clicks "Sign in with Google". Instead of being signed in, or seeing a helpful message, the popup shows the raw API response `{"message":"Duplicate Entry"}` from the Google callback URL.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/login
- Failing request: https://api.practicesoftwaretesting.com/auth/cb/google (callback after Google account selection)
- Browsers: Microsoft Edge _<version>_ and Google Chrome _<version>_, Windows 11. Fails in normal windows and in incognito, so it does not depend on the browser or on an existing Google session.
- Found: 2026-12-12

## Preconditions

- Not logged in to Toolshop.
- The tester's Google email address is already registered on Toolshop through the normal registration form (email + password).
- A Google account with that same email.

## Steps to reproduce

1. Open an incognito window and go to https://practicesoftwaretesting.com/auth/login.
2. Click "Sign in with Google". Google's sign-in page opens in a popup.
3. Sign in with the Google account whose email is already registered on Toolshop.

## Expected result

The user is signed in to their existing Toolshop account (the Google identity is linked to it), **or** the login page shows a clear message such as "An account with this email already exists - sign in with your password". The user never sees a raw API error.

## Actual result

The popup opens https://api.practicesoftwaretesting.com/auth/cb/google... and shows only `{"message":"Duplicate Entry"}`. The user is not signed in, and the login page shows no message.

## Notes

- The "Sign in with Google" button itself works: in incognito it opens Google's sign-in page. The error appears only after Google sends the user back to Toolshop.
- In a normal window already signed in to Google, Google skips its account chooser by design and goes straight to the callback, so the error appears at once. This is the same defect, not a second one.
- The message suggests the backend tries to create a new user for the Google email instead of finding the existing one.

## Severity and priority

- Suggested severity: Medium. Google sign-in is unusable for existing customers who registered with that email. Password login still works as a workaround.
- Suggested priority: Medium, subject to team triage.

## Reproducibility and evidence

Reproduced _<X of Y>_ times.

Normal window (Edge):

![Google sign-in popup shows Duplicate Entry in a normal window](./google-signin-duplicate-entry.png)

Incognito window, after signing in to Google with the same account:

![Google sign-in popup shows Duplicate Entry in incognito](./google-signin-duplicate-entry-incognito.png)
