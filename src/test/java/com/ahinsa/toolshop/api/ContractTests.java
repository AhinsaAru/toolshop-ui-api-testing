package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.clients.CartClient;
import com.ahinsa.toolshop.api.clients.FavoritesClient;
import com.ahinsa.toolshop.api.clients.ProductsClient;
import com.ahinsa.toolshop.api.models.request.LoginRequest;
import com.ahinsa.toolshop.api.models.response.CartResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;
import java.util.List;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Contract tests: responses are checked against the OpenAPI spec with NO known-defect exceptions.
 *
 * <p>The filter in SpecBuilder tolerates reported defects so functional tests can run. These tests check
 * each reported defect directly: a test is skipped only while every error is the reported symptom, fails
 * on any other error, and passes once the API and the spec agree. So a fix or a new mismatch is noticed.
 */
public class ContractTests extends BaseApiTest {

    private final ProductsClient productsClient = new ProductsClient();
    private final CartClient cartClient = new CartClient();
    private final FavoritesClient favoritesClient = new FavoritesClient();

    @Test(description = "Contract: GET /products page matches the spec (no known defects)")
    public void productListMatchesSpec() {
        Response response = productsClient.listProducts(1);

        assertMatchesSpec(OpenApiContract.strictViolations("GET", "/products", response), "GET /products");
    }

    @Test(description = "Contract: 401 for GET /users/me without a token matches the spec")
    public void unauthorizedResponseMatchesSpec() {
        Response response = usersClient.getCurrentUserWithoutToken();

        assertMatchesSpec(OpenApiContract.strictViolations("GET", "/users/me", response), "GET /users/me (401)");
    }

    @Test(description = "Contract #18: POST /favorites status matches the spec")
    public void favoriteCreationMatchesSpec() {
        Response response = favoritesClient.addFavorite(newCustomerToken(), inStockProduct().id());

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("POST", "/favorites", response),
                "#18 api-favorites-post-returns-201-spec-says-200", "Response status 201 not defined");
    }

    @Test(description = "Contract #19: 401 body for a failed login matches the spec")
    public void failedLoginBodyMatchesSpec() {
        // An unknown email: no real account is involved, so nothing can be locked.
        Response response = authClient.login(new LoginRequest("no.such.user.contract@example.com", "Wrong@12345"));

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("POST", "/users/login", response),
                "#19 api-login-401-body-uses-error-not-message", "property 'error' is not defined");
    }

    @Test(description = "Contract #20: POST /users/register response matches the spec")
    public void registrationResponseMatchesSpec() {
        Response response = usersClient.register(TestDataFactory.newCustomer());

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("POST", "/users/register", response),
                "#20 api-user-optional-fields-null-but-spec-says-string",
                "null found, string expected at /(address/|dob)");
    }

    @Test(description = "Contract #21: 422 validation error body matches the spec")
    public void validationErrorBodyMatchesSpec() {
        Response response = usersClient.register(new User("", "", TestDataFactory.newCustomer().email(), "short"));

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("POST", "/users/register", response),
                "#21 api-422-body-not-documented", "No response body is expected but one was found");
    }

    @Test(description = "Contract #23: GET /products/{id} matches the spec")
    public void productDetailMatchesSpec() {
        String productId = inStockProduct().id();
        Response response = productsClient.getProduct(productId);

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("GET", "/products/" + productId, response),
                "#23 api-product-detail-specs-not-documented", "property 'specs' is not defined");
    }

    @Test(description = "Contract #24: GET /carts/{id} with an item matches the spec")
    public void cartResponseMatchesSpec() {
        String cartId = cartClient.createCart().as(CartResponse.class).id();
        cartClient.addItem(cartId, inStockProduct().id(), 1);
        Response response = cartClient.getCart(cartId);

        assertMatchesSpecOrKnownDefect(OpenApiContract.strictViolations("GET", "/carts/" + cartId, response),
                "#24 api-cart-responses-differ-from-spec",
                "property '(additional_discount_percentage|lat|lng|cart_items)' is not defined");
    }

    private static void assertMatchesSpec(List<String> violations, String operation) {
        Assert.assertTrue(violations.isEmpty(), operation + " should match the OpenAPI spec, but: " + violations);
    }

    /** Skips only while every violation is the reported symptom; any other violation fails the test. */
    private static void assertMatchesSpecOrKnownDefect(List<String> violations, String defect, String symptomRegex) {
        boolean onlyKnownSymptom = !violations.isEmpty()
                && violations.stream().allMatch(violation -> violation.matches(".*(" + symptomRegex + ").*"));
        if (onlyKnownSymptom) {
            throw new SkipException("Known defect " + defect + " still present: " + violations);
        }
        Assert.assertTrue(violations.isEmpty(),
                "Response should match the OpenAPI spec (known defect " + defect + " aside), but: " + violations);
    }
}
