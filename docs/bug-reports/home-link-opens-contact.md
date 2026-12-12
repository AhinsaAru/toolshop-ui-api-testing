# Bug report: "Home" navigation link opens the Contact page

## Summary

On the with-bugs version, the "Home" link in the main navigation opens the Contact page instead of the home page.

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
2. Click "Contakt" in the main navigation.
3. Click "Home" in the main navigation.

## Expected result

The home page (product list) opens. On the standard site, "Home" opens `https://practicesoftwaretesting.com/`.

## Actual result

The browser stays on `https://with-bugs.practicesoftwaretesting.com/#/contact`. The link's `href` is `#/contact`, so clicking "Home" from the home page also opens the Contact page.

## Severity and priority

- Suggested severity: Medium. Users cannot return to the product list with the main navigation link. Workaround: click the logo or use the browser's Back button.
- Suggested priority: Medium, subject to team triage.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Home link leads to the Contact page](./home-link-opens-contact.png)
