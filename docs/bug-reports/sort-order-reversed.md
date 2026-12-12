# Bug report: Sort options apply the opposite order

## Summary

On the with-bugs version, choosing "Name (A - Z)" sorts products Z to A, and choosing "Price (Low - High)" sorts products from highest to lowest price.

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/
- Comparison: Standard site at https://practicesoftwaretesting.com/
- Browser: Chrome 158.0.8127.108 (headless, 1400x1000), Windows 11
- Found: 2026-12-11

## Preconditions

Fresh browser session on the home page. No search or filter applied.

## Steps to reproduce

1. Open the with-bugs home page.
2. In the "Sorth" dropdown, select "Name (A - Z)".
3. Read the product names on page 1.
4. Reload the page and select "Price (Low - High)".
5. Read the prices on page 1.

## Expected result

- "Name (A - Z)" lists products alphabetically from A. On the standard site the first product is "Adjustable Wrench".
- "Price (Low - High)" lists the cheapest products first. On the standard site page 1 starts at $3.55.

## Actual result

- "Name (A - Z)" shows: Wood Saw, Thor Hammer, Slip Joint Pliers, Sledgehammer, Sheet Sander, Random Orbit Sander, Pliers, Phillips Screwdriver, Open-end Spanners (Set). That is Z to A.
- "Price (Low - High)" shows: $125.23, $119.24, $100.79, $80.19, $73.59, $66.54, $58.48, $48.41, $46.50. That is high to low.

Additional observation: the option values in the page source are swapped. "Name (A - Z)" has the value `name,desc`, and "Price (Low - High)" has the value `price,desc`.

## Severity and priority

- Suggested severity: Medium. Sorting is a core shopping feature and returns misleading results. There is a workaround: pick the opposite option.
- Suggested priority: High, subject to team triage.

## Reproducibility and evidence

Reproduced 2 of 2 times in fresh browser sessions.

![Name A-Z shows Z-A](./sort-name-a-z-reversed.png)
![Price Low-High shows High-Low](./sort-price-low-high-reversed.png)
