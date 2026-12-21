package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import com.ahinsa.toolshop.api.models.request.LoginRequest;
import com.ahinsa.toolshop.api.models.response.TokenResponse;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Provides API operations for authentication, and caches one token per user so each user logs in once. */
public class AuthClient {

    private static final Map<String, String> TOKENS = new ConcurrentHashMap<>();

    /** POST /users/login: spec says 200 with a token, 401 for wrong credentials. */
    public Response login(LoginRequest credentials) {
        return given()
                .spec(SpecBuilder.requestSpec())
                .body(credentials)
                .when()
                .post("/users/login");
    }

    /** GET /users/logout with the user's token: spec says 200 and the token is invalidated. */
    public Response logout(String token) {
        return given()
                .spec(SpecBuilder.authSpec(token))
                .when()
                .get("/users/logout");
    }

    /**
     * Returns a valid token for the user, logging in only the first time it is asked for that user.
     * Fewer logins keep the load on the public API low and avoid lockouts.
     */
    public String tokenFor(User user) {
        return TOKENS.computeIfAbsent(user.email(), email -> {
            Response response = login(new LoginRequest(user.email(), user.password()));
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Login failed for test user " + email
                        + ": HTTP " + response.statusCode() + " " + response.asString());
            }
            return response.as(TokenResponse.class).accessToken();
        });
    }
}
