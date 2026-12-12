package com.ahinsa.toolshop.dataproviders;

/**
 * One row of password-strength.json.
 * labelWhileLagging is the label the page shows while the known "one keystroke behind" defect exists:
 * the strength of the password without its last character ("" = no label highlighted).
 */
public record PasswordStrengthData(
        String testCaseId,
        String description,
        String password,
        String expectedLabel,
        String labelWhileLagging) {

    /** Shown as the test name in TestNG and ExtentReports, e.g. "REG-008: 2 rules (lower, upper) - Moderate". */
    @Override
    public String toString() {
        return testCaseId + ": " + description;
    }
}
