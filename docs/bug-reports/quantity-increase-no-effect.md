# Bug report: Quantity "+" button on the product page does not increase the quantity

## Summary

On the with-bugs version, clicking the "+" (increase quantity) button on a product details page leaves the quantity at 1.

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/product/1 (Combination Pliers)
- Comparison: Standard site at https://practicesoftwaretesting.com/
- Browser: Chrome 158.0.8127.108 (headless, 1400x1000), Windows 11
- Found: 2026-12-11

## Preconditions

None.

## Steps to reproduce

1. Open https://with-bugs.practicesoftwaretesting.com/#/product/1.
2. Note that the quantity field shows 1.
3. Click the "+" button 3 times.

## Expected result

The quantity increases by 1 per click, reaching 4. On the standard site one click changes 1 to 2.

## Actual result

The quantity stays at 1 after every click.

Workaround: typing a number into the quantity field works. Typing 3 and adding to cart puts 3 items in the cart.

## Severity and priority

- Suggested severity: Medium. A core purchase control does not work. A workaround exists.
- Suggested priority: High, subject to team triage.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Quantity stays at 1 after clicking plus](./quantity-plus-no-effect.png)
