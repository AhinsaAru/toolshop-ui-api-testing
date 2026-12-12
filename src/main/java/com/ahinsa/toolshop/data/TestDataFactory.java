package com.ahinsa.toolshop.data;

import com.ahinsa.toolshop.data.models.Address;
import com.ahinsa.toolshop.data.models.RegistrationForm;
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

    /** A complete, valid registration form: a new customer plus the fictional address. */
    public static RegistrationForm newRegistrationForm() {
        User customer = newCustomer();
        Address address = newAddress();
        return new RegistrationForm(
                customer.firstName(),
                customer.lastName(),
                "1990-01-15",
                address.countryCode(),
                address.postalCode(),
                address.houseNumber(),
                address.street(),
                address.city(),
                address.state(),
                "0612345678",
                customer.email(),
                customer.password());
    }

    /**
     * A password of exactly the given length (minimum 4) that meets every displayed rule:
     * upper, lower, number and symbol. Used for the length boundary (7 vs 8 characters).
     */
    public static String compliantPassword(int length) {
        String rules = "Qa$1";
        String filler = UUID.randomUUID().toString().replace("-", "");
        return rules + filler.substring(0, length - rules.length());
    }

    /** A clearly fictional address; no real person's data is used. */
    public static Address newAddress() {
        return new Address("NL", "1234AB", "12", "Test Street", "Test City", "Test State");
    }
}
