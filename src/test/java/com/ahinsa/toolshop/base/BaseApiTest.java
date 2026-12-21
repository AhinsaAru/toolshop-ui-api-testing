package com.ahinsa.toolshop.base;

import com.ahinsa.toolshop.api.clients.AuthClient;
import com.ahinsa.toolshop.api.clients.ProductsClient;
import com.ahinsa.toolshop.api.clients.UsersClient;
import com.ahinsa.toolshop.api.models.response.ProductPage;
import com.ahinsa.toolshop.api.models.response.ProductResponse;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;

/**
 * Shared setup for API tests: one throwaway customer, registered and logged in once per run.
 * Tests that only need "a logged-in customer" reuse it; tests that change account state
 * (orders, favorites) get their own through newCustomerToken(), so tests never depend on each other.
 */
public abstract class BaseApiTest {

    private static User customer;

    protected final AuthClient authClient = new AuthClient();
    protected final UsersClient usersClient = new UsersClient();

    /** The run's shared customer, registered on first use (synchronized so it happens only once). */
    protected static synchronized User customer() {
        if (customer == null) {
            customer = registerNewCustomer();
        }
        return customer;
    }

    /** A token for the shared customer; AuthClient logs in only the first time. */
    protected String customerToken() {
        return authClient.tokenFor(customer());
    }

    /** Registers a brand-new customer and returns their token, for tests that change account state. */
    protected String newCustomerToken() {
        return authClient.tokenFor(registerNewCustomer());
    }

    /** The first in-stock product on page 1, read live because the demo data is reseeded with new ids. */
    protected ProductResponse inStockProduct() {
        Response response = new ProductsClient().listProducts(1);
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Setup failed: GET /products returned HTTP " + response.statusCode());
        }
        return response.as(ProductPage.class).data().stream()
                .filter(product -> Boolean.TRUE.equals(product.inStock()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Setup failed: no in-stock product on page 1."));
    }

    /** Registers a brand-new customer, for tests that also need the email and password (e.g. to log in again). */
    protected static User registerNewCustomer() {
        User newCustomer = TestDataFactory.newCustomer();
        Response response = new UsersClient().register(newCustomer);
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Setup failed: could not register an API test customer: HTTP "
                    + response.statusCode() + " " + response.asString());
        }
        return newCustomer;
    }
}
