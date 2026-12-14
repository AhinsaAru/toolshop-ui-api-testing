package com.ahinsa.toolshop.api.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body of POST /users/login, as defined in the OpenAPI spec. */
public record LoginRequest(
        @JsonProperty("email") String email,
        @JsonProperty("password") String password) {
}
