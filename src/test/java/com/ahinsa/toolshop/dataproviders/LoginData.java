package com.ahinsa.toolshop.dataproviders;

/**
 * One row of login-negative.json; a null expected message means that message is not checked.
 * The email "{registered}" means: use a fresh throwaway account created for this test.
 */
public record LoginData(
        String testCaseId,
        String description,
        String email,
        String password,
        String expectedLoginError,
        String expectedEmailError,
        String expectedPasswordError) {

    public static final String REGISTERED_ACCOUNT = "{registered}";

    public boolean needsRegisteredAccount() {
        return REGISTERED_ACCOUNT.equals(email);
    }

    /** Shown as the test name in TestNG and ExtentReports, e.g. "LOGIN-004: Email empty". */
    @Override
    public String toString() {
        return testCaseId + ": " + description;
    }
}
