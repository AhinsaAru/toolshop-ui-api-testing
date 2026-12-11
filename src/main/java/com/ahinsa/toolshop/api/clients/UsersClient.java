package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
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
}
