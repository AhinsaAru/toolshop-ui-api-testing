package com.ahinsa.toolshop.dataproviders;

import com.ahinsa.toolshop.utils.JsonUtil;
import java.util.List;
import org.testng.annotations.DataProvider;

/** Provides data sets for registration tests, loaded from testdata JSON. */
public final class RegistrationDataProvider {
    private static final String INVALID_REGISTRATIONS_FILE = "/testdata/registration-negative.json";
    private static final String PASSWORD_STRENGTH_FILE = "/testdata/password-strength.json";

    private RegistrationDataProvider() {
    }

    @DataProvider(name = "invalidRegistrations")
    public static Object[][] invalidRegistrations() {
        List<RegistrationData> rows = JsonUtil.readList(INVALID_REGISTRATIONS_FILE, RegistrationData.class);
        return rows.stream()
                .map(row -> new Object[] {row})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "passwordStrengths")
    public static Object[][] passwordStrengths() {
        List<PasswordStrengthData> rows = JsonUtil.readList(PASSWORD_STRENGTH_FILE, PasswordStrengthData.class);
        return rows.stream()
                .map(row -> new Object[] {row})
                .toArray(Object[][]::new);
    }
}
