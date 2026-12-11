package com.ahinsa.toolshop.dataproviders;

import com.ahinsa.toolshop.utils.JsonUtil;
import java.util.List;
import org.testng.annotations.DataProvider;

/** Provides data sets for registration tests, loaded from testdata JSON. */
public final class RegistrationDataProvider {
    private static final String INVALID_REGISTRATIONS_FILE = "/testdata/registration-negative.json";

    private RegistrationDataProvider() {
    }

    @DataProvider(name = "invalidRegistrations")
    public static Object[][] invalidRegistrations() {
        List<RegistrationData> rows = JsonUtil.readList(INVALID_REGISTRATIONS_FILE, RegistrationData.class);
        return rows.stream()
                .map(row -> new Object[] {row})
                .toArray(Object[][]::new);
    }
}
