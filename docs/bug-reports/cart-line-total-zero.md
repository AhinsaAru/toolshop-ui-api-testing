# Bug report: Cart line total always shows $00.00

## Summary

On the with-bugs version, the "Total" column for each cart line shows "$00.00" instead of quantity × price. The cart grand total is correct.

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/checkout
- Comparison: Standard site at https://practicesoftwaretesting.com/
- Browser: Chrome 158.0.8127.108 (headless, 1400x1000), Windows 11
- Found: 2026-12-11

## Preconditions

Guest user (not logged in), empty cart.

## Steps to reproduce

1. Open https://with-bugs.practicesoftwaretesting.com/#/product/1 (Combination Pliers, $14.15).
2. Type 3 in the quantity field and click "Add to cart".
3. Open the cart (cart icon in the navigation).
4. Read the "Total" column for the Combination Pliers line, and the cart total.

## Expected result

The line total shows $42.45 (3 × $14.15), and the cart total shows $42.45.

## Actual result

- The line total shows **$00.00**.
- The cart total shows $42.45, which is correct.

Reproduced with quantity 1 as well: the line total was $00.00 and the cart total was $14.15.

Additional observation: the table header reads "Item | Quantity | Price | Total | Total". The last column, which holds the remove (X) button, is also labelled "Total".

## Severity and priority

- Suggested severity: Medium. Wrong price information is shown during checkout, although the amount charged (cart total) is correct.
- Suggested priority: High, subject to team triage. Price display errors damage customer trust.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions (quantities 1 and 3).

![Cart line total shows $00.00](./cart-line-total-zero.png)
