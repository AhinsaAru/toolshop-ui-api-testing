# Bug report: Brand filter shows placeholder names "Brand name 1" to "Brand name 10"

## Summary

On the with-bugs version, the "By brand" filter lists placeholder labels ("Brand name 1" … "Brand name 10") instead of real brand names.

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
2. Scroll to the "By brand" section in the left filter panel.

## Expected result

Real brand names are listed. The standard site shows names such as "ForgeFlex Tools" and "MightyCraft Hardware".

## Actual result

The labels read "Brand name 1" to "Brand name 10". The filter itself works: checking "Brand name 1" changes the product list. But users cannot tell which brand they are selecting.

## Severity and priority

- Suggested severity: Low. The filter works, but it is unusable without knowing which brand each label means.
- Suggested priority: Low, subject to team triage.

## Reproducibility and evidence

Reproduced 3 of 3 times in fresh browser sessions.

![Brand filter with placeholder names](./brand-filter-placeholder-names.png)
