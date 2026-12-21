package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import com.ahinsa.toolshop.api.models.request.ChangePasswordRequest;
import com.ahinsa.toolshop.data.models.User;
import io.restassured.response.Response;

/** Provides API operations for users. Returns the raw Response so tests decide what to assert. */
public class UsersClient {

    /** POST /users/register: spec says 201 on success, 422 for validation errors. */
    public Response register(User user) {
        return given()
                .spec(SpecBuilder.requestSpec())
                .body(user)
                .when()
                .post("/users/register");
    }

    /** GET /users/me with the user's token: spec says 200 with the user. */
    public Response getCurrentUser(String token) {
        return given()
                .spec(SpecBuilder.authSpec(token))
                .when()
                .get("/users/me");
    }

    /** POST /users/change-password with the user's token: spec says 200 on success. */
    public Response changePassword(String token, ChangePasswordRequest passwords) {
        return given()
                .spec(SpecBuilder.authSpec(token))
                .body(passwords)
                .when()
                .post("/users/change-password");
    }

    /** GET /users/me without any token: spec says 401. */
    public Response getCurrentUserWithoutToken() {
        return given()
                .spec(SpecBuilder.requestSpec())
                .when()
                .get("/users/me");
    }
}
