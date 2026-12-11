package com.ahinsa.toolshop.dataproviders;

import com.ahinsa.toolshop.data.models.RegistrationField;

/**
 * One row of registration-negative.json: start from a valid form, set one field to value
 * ("" = left blank), and expect that field alone to be flagged.
 * A null expectedError means the message wording is not checked (see the row's description).
 */
public record RegistrationData(
        String testCaseId,
        String description,
        RegistrationField field,
        String value,
        String expectedError) {

    /** Shown as the test name in TestNG and ExtentReports, e.g. "REG-003: Email without @". */
    @Override
    public String toString() {
        return testCaseId + ": " + description;
    }
}
