package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Error body. The spec documents {"message": ...}; "error" is mapped too because POST /users/login
 * returns {"error": ...} (known defect #19), so tests can read either without failing to parse.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorResponse(
        @JsonProperty("message") String message,
        @JsonProperty("error") String error) {
}
