# Bug report: Categories menu shows an "UNDEFINED" item that opens an empty category

## Summary

On the with-bugs version, the Categories menu contains an item labelled "UNDEFINED". It opens `#/category/undefined`, titled "Category: Undefined", with no products.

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
3. Click "UNDEFINED".

## Expected result

Every Categories menu item shows a real category name and opens that category's product list. The standard site has no "UNDEFINED" item.

## Actual result

The item reads "UNDEFINED" (element `data-test="nav-robotic-tools"`). It opens `#/category/undefined` with the title "Category: Undefined" and 0 products.

## Severity and priority

- Suggested severity: Low. A broken menu entry, but no data is lost and other categories still work.
- Suggested priority: Medium, subject to team triage. It is highly visible in the main navigation.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Categories menu with UNDEFINED](./categories-menu-chainsaws-undefined.png)
![Undefined category page with no products](./undefined-category-empty.png)
