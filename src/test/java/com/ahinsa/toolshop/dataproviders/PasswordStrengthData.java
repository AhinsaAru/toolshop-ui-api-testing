package com.ahinsa.toolshop.dataproviders;

/** One row of password-strength.json: a password and the strength label the page should highlight for it. */
public record PasswordStrengthData(
        String testCaseId,
        String description,
        String password,
        String expectedLabel) {

    /** Shown as the test name in TestNG and ExtentReports, e.g. "REG-008: 2 rules (lower, upper) - Moderate". */
    @Override
    public String toString() {
        return testCaseId + ": " + description;
    }
}
