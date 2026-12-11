package com.ahinsa.toolshop.dataproviders;

import com.ahinsa.toolshop.utils.JsonUtil;
import java.util.List;
import org.testng.annotations.DataProvider;

/** Provides data sets for authentication tests, loaded from testdata JSON. */
public final class AuthDataProvider {
    private static final String INVALID_LOGINS_FILE = "/testdata/login-negative.json";

    private AuthDataProvider() {
    }

    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        List<LoginData> rows = JsonUtil.readList(INVALID_LOGINS_FILE, LoginData.class);
        return rows.stream()
                .map(row -> new Object[] {row})
                .toArray(Object[][]::new);
    }
}
