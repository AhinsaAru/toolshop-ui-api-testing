package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** The fields of the spec's UserResponse that the tests use (register 201, GET /users/me 200). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserResponse(
        @JsonProperty("id") String id,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("email") String email) {
}
