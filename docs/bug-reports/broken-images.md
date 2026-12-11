# Bug report: Logo, search icon and a product image fail to load

## Summary

On the with-bugs version, the site logo and the icon next to the "Search" heading show as broken images. One product card image also fails to load.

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
2. Look at the logo at the top left of the navigation bar.
3. Look at the icon next to the "Search" heading in the left panel.
4. Scroll through the product cards on page 1.

## Expected result

The logo, the Search icon and all product images load, as on the standard site.

## Actual result

- The logo and the Search heading icon show the broken-image icon. Both point to `https://with-bugs.practicesoftwaretesting.com/broken.png`, which does not load.
- A product card image, `assets/img/products/pliers05.jpeg`, does not load on page 1.
- The logo and Search icon have empty `alt` text, so screen-reader users get no description either.

## Severity and priority

- Suggested severity: Low. Cosmetic; no functional loss.
- Suggested priority: Low, subject to team triage. The logo is on every page.

## Reproducibility and evidence

Reproduced 2 of 2 times in fresh browser sessions.

![Broken logo and Search icon](./home-broken-images-and-serch-typo.png)
