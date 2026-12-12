package com.ahinsa.toolshop.data.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents test user data; serialised by Jackson into the UserRequest body of POST /users/register.
 * Only the fields the OpenAPI spec marks as required are included.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record User(
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("email") String email,
        @JsonProperty("password") String password) {

    /** The name the site header shows for a signed-in user, e.g. "Jane Doe". */
    public String fullName() {
        return firstName + " " + lastName;
    }
}
