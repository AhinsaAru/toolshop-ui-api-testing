# Bug report: Sort heading typo

## Summary

The product-list sort section heading contains an extra trailing "h" on the with-bugs version.

## Environment

- Application: Practice Software Testing - Toolshop v5.0 with bugs
- URL: https://with-bugs.practicesoftwaretesting.com/#/?bug-hunting=true
- Comparison: Standard site at https://practicesoftwaretesting.com/
- Browser and operating-system versions: Not recorded
- Found: 2026-12-11

## Preconditions

Open the product listing on the with-bugs version.

## Steps to reproduce

1. Open the with-bugs version.
2. Locate the sort dropdown in the product-list filters.
3. Read the heading above the dropdown.
4. Compare the same heading on the standard site.

## Expected result

The heading reads "Sort," matching the standard site and accurately labeling the control.

## Actual result

The heading reads "Sorth" on the with-bugs version. The standard site displays "Sort."

## Severity and priority

- Suggested severity: Low - cosmetic text defect; the sort control itself was not exercised.
- Suggested priority: Low, subject to team triage.

## Reproducibility and evidence

Reproduced by comparing the with-bugs and standard versions during the same inspection. The screenshot shows the with-bugs heading.

![With-bugs sort heading](./sort-heading-typo.png)
