# Bug report: Password strength indicator never highlights a level and the bar stays empty

## Summary

On the registration page, the "Password strength" indicator (Weak / Moderate / Strong / Very Strong / Excellent and a coloured bar) does not react to the password. Even with a password that meets every displayed rule, no label is highlighted and the bar stays at 0%.

## Environment

- Application: Practice Software Testing - Toolshop (standard version)
- URL: https://practicesoftwaretesting.com/auth/register
- Browser: Google Chrome 159.0.8154.113 (re-check on 2026-12-21), Windows 11. Also seen in an automated Chrome run (Selenium).
- Found: 2026-12-12

## Preconditions

Not logged in; registration page freshly loaded; Register not clicked.

## Steps to reproduce

1. Click in the Password field.
2. Type `aB1!xyzw`.
3. Look at the "Password strength" labels and the bar below them.

## Expected result

As the password is typed, the label for the current strength is highlighted and the bar fills. The page's own code defines five levels, one per rule met (at least 8 characters, lowercase, uppercase, number, symbol): `aB1!xyzw` meets all five and should show "Excellent" with a full bar.

## Actual result

- All four rule hints above the indicator turn green, so the page did read the password.
- No strength label is highlighted. In the DOM, none of the five `<span>` elements has a class.
- The bar stays empty: `<div class="fill" style="width: 0%;">`.

## Notes

- Automated check (REG-008/REG-009, 7 checks with 1 to 8 characters, typed whole or one key at a time): no label was highlighted in any of them.
- An earlier manual observation of the label lagging one keystroke behind could not be reproduced: in later checks the indicator did not change at all.

## Severity and priority

- Suggested severity: Low. Registration still works and the rule hints and validation are correct; only the strength feedback is missing.
- Suggested priority: Medium. The bug affects every new user on the registration page. Subject to team triage.

## Reproducibility and evidence

Automated: 7 of 7 checks (2026-12-12). Re-checked 2026-12-21 in Google Chrome 159.0.8154.113 (headless, Selenium): reproduced 3 of 3 times with `aB1!xyzw`, each in a new browser.

![Password aB1!xyzw entered, no strength label highlighted, bar width 0%](./password-strength-indicator-never-updates.png)
