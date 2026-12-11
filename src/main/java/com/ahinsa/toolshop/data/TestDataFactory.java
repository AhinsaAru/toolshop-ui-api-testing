package com.ahinsa.toolshop.data;

import com.ahinsa.toolshop.data.models.Address;
import com.ahinsa.toolshop.data.models.User;
import java.util.UUID;

/** Creates controlled, unique test data so every test can run independently. */
public final class TestDataFactory {

    private TestDataFactory() {
    }

    /**
     * A new customer with a unique email on example.com (a reserved domain, so no real inbox is used).
     * The password meets the spec rules: at least 8 characters with upper, lower, number and symbol.
     */
    public static User newCustomer() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "Qa",
                "Tester",
                "toolshop.qa." + uniqueId + "@example.com",
                "Qa$" + uniqueId + "Zz9");
    }

    /** A clearly fictional address; no real person's data is used. */
    public static Address newAddress() {
        return new Address("NL", "1234AB", "12", "Test Street", "Test City", "Test State");
    }
}
