package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.models.request.LoginRequest;
import com.ahinsa.toolshop.api.models.response.TokenResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains API tests for authentication (login, logout).
 * Every response is also checked against the OpenAPI spec by the filter in SpecBuilder.
 */
public class AuthApiTests extends BaseApiTest {

    @Test(description = "POST /users/login: valid credentials return a bearer token")
    public void validLoginReturnsBearerToken() {
        User user = customer();

        Response response = authClient.login(new LoginRequest(user.email(), user.password()));

        Assert.assertEquals(response.statusCode(), 200, "A valid login should return HTTP 200.");
        TokenResponse token = response.as(TokenResponse.class);
        Assert.assertNotNull(token.accessToken(), "The login response should contain access_token.");
        Assert.assertFalse(token.accessToken().isBlank(), "access_token should not be empty.");
        Assert.assertEquals(token.tokenType().toLowerCase(), "bearer", "token_type should be bearer.");
        Assert.assertTrue(token.expiresIn() != null && token.expiresIn() > 0,
                "expires_in should be a positive number of seconds, but was " + token.expiresIn());
    }

    @Test(description = "POST /users/login: wrong password returns 401 and no token")
    public void wrongPasswordIsRejected() {
        // Runs once against the throwaway customer only: repeated failures can lock an account (spec: 423).
        User user = customer();

        Response response = authClient.login(new LoginRequest(user.email(), user.password() + "-wrong"));

        Assert.assertEquals(response.statusCode(), 401, "A wrong password should return HTTP 401.");
        Assert.assertNull(response.as(TokenResponse.class).accessToken(),
                "A rejected login must not return an access_token.");
    }

    @Test(description = "GET /users/logout: the token stops working after logout (state transition)")
    public void logoutInvalidatesToken() {
        // Own customer: logging out the shared one would break other tests that use its token.
        String token = newCustomerToken();
        Assert.assertEquals(usersClient.getCurrentUser(token).statusCode(), 200,
                "Before logout the token should work on GET /users/me.");

        Response logout = authClient.logout(token);

        Assert.assertEquals(logout.statusCode(), 200, "Logging out should return HTTP 200.");
        Assert.assertEquals(usersClient.getCurrentUser(token).statusCode(), 401,
                "After logout the same token should be rejected with HTTP 401.");
    }
}
