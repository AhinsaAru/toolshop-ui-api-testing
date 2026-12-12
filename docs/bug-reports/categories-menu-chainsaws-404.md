# Bug report: Categories menu item "Chainsaws" opens a 404 page

## Summary

On the with-bugs version, the Categories menu shows "Chainsaws" where the standard site shows "Special Tools". Clicking it opens "404 Error Page Not Found".

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/
- Comparison: Standard site at https://practicesoftwaretesting.com/
- Browser: Chrome 158.0.8127.108 (headless, 1400x1000), Windows 11
- Found: 2026-12-11

## Preconditions

None.

## Steps to reproduce

1. Open the with-bugs home page.
2. Click "Categories" in the main navigation.
3. Click "Chainsaws".

## Expected result

The menu item reads "Special Tools" and opens the Special Tools category page, as on the standard site (`/category/special-tools`).

## Actual result

The menu item reads "Chainsaws" and links to `#/chainsaws`. The page shows "404 Error Page Not Found".

## Severity and priority

- Suggested severity: Medium. A main navigation item leads to an error page.
- Suggested priority: Medium, subject to team triage.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Categories menu with Chainsaws and UNDEFINED](./categories-menu-chainsaws-undefined.png)
![Chainsaws opens a 404 page](./chainsaws-menu-404.png)
