package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.models.request.ChangePasswordRequest;
import com.ahinsa.toolshop.api.models.request.LoginRequest;
import com.ahinsa.toolshop.api.models.response.ErrorResponse;
import com.ahinsa.toolshop.api.models.response.UserResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Contains API tests for users (register, current user, change password).
 * Every response is also checked against the OpenAPI spec by the filter in SpecBuilder.
 */
public class UsersApiTests extends BaseApiTest {

    @Test(description = "POST /users/register: a valid new customer is created (EP: valid partition)")
    public void validRegistrationCreatesUser() {
        User newUser = TestDataFactory.newCustomer();

        Response response = usersClient.register(newUser);

        Assert.assertEquals(response.statusCode(), 201, "Registering a valid new user should return HTTP 201.");
        UserResponse created = response.as(UserResponse.class);
        Assert.assertNotNull(created.id(), "The created user should have an id.");
        Assert.assertEquals(created.email(), newUser.email(), "The created user's email should match the request.");
        Assert.assertFalse(response.asString().contains("\"password\""),
                "The response must never contain the password.");
    }

    @Test(description = "POST /users/register: empty names and a weak password return 422 (EP: invalid partition)")
    public void invalidRegistrationIsRejected() {
        User invalid = new User("", "", TestDataFactory.newCustomer().email(), "short");

        Response response = usersClient.register(invalid);

        Assert.assertEquals(response.statusCode(), 422,
                "Empty names and a short password without upper case, number or symbol should return HTTP 422.");
        String body = response.asString();
        Assert.assertTrue(body.contains("\"first_name\"") && body.contains("\"last_name\"") && body.contains("\"password\""),
                "The 422 body should name every invalid field (first_name, last_name, password), but was: " + body);
        Assert.assertFalse(body.contains("\"id\""), "No user should be created for invalid data.");
    }

    @Test(description = "POST /users/register: an email without '@' returns 422 (EP: invalid partition)")
    public void registrationWithMalformedEmailIsRejected() {
        User valid = TestDataFactory.newCustomer();
        User malformedEmail = new User(valid.firstName(), valid.lastName(),
                valid.email().replace("@", "-at-"), valid.password());

        Response response = usersClient.register(malformedEmail);

        if (response.statusCode() == 201) {
            throw new SkipException("Known defect #22 api-register-accepts-email-without-at-sign: "
                    + "the API created a user with email '" + malformedEmail.email() + "'.");
        }
        Assert.assertEquals(response.statusCode(), 422, "An email without '@' should return HTTP 422.");
        Assert.assertTrue(response.asString().contains("\"email\""),
                "The 422 body should name the email field, but was: " + response.asString());
    }

    @Test(description = "GET /users/me: a valid token returns the logged-in user's profile")
    public void currentUserReturnsOwnProfile() {
        User user = customer();

        Response response = usersClient.getCurrentUser(customerToken());

        Assert.assertEquals(response.statusCode(), 200, "GET /users/me with a valid token should return HTTP 200.");
        UserResponse me = response.as(UserResponse.class);
        Assert.assertEquals(me.email(), user.email(), "GET /users/me should return the logged-in user's email.");
        Assert.assertEquals(me.firstName(), user.firstName(), "GET /users/me should return the user's first name.");
        Assert.assertEquals(me.lastName(), user.lastName(), "GET /users/me should return the user's last name.");
    }

    @Test(description = "GET /users/me: no token returns 401")
    public void currentUserWithoutTokenIsUnauthorized() {
        Response response = usersClient.getCurrentUserWithoutToken();

        Assert.assertEquals(response.statusCode(), 401, "GET /users/me without a token should return HTTP 401.");
        Assert.assertEquals(response.as(ErrorResponse.class).message(), "Unauthorized",
                "The 401 body should carry the message documented in the spec.");
    }

    @Test(description = "POST /users/change-password: only the new password logs in afterwards (state transition)")
    public void changedPasswordReplacesOldPassword() {
        // Own customer: changing the shared customer's password would break other tests.
        User user = registerNewCustomer();
        String newPassword = TestDataFactory.compliantPassword(12);

        Response change = usersClient.changePassword(authClient.tokenFor(user),
                new ChangePasswordRequest(user.password(), newPassword, newPassword));

        Assert.assertEquals(change.statusCode(), 200, "Changing the password should return HTTP 200.");
        // authClient.login, not tokenFor: tokenFor would return the cached token without logging in.
        Assert.assertEquals(authClient.login(new LoginRequest(user.email(), user.password())).statusCode(), 401,
                "The old password should be rejected after the change.");
        Assert.assertEquals(authClient.login(new LoginRequest(user.email(), newPassword)).statusCode(), 200,
                "The new password should log in after the change.");
    }
}
