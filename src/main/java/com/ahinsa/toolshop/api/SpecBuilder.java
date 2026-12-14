package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds the shared request specifications for every API client: base URI, JSON headers and the
 * OpenAPI validation filter, so every response is checked against the spec without tests asking for it.
 */
public final class SpecBuilder {

    private SpecBuilder() {
    }

    /** For public endpoints and for calls that must be sent without a token. */
    public static RequestSpecification requestSpec() {
        return baseBuilder().build();
    }

    /** For endpoints that need a logged-in user: adds "Authorization: Bearer <token>". */
    public static RequestSpecification authSpec(String token) {
        return baseBuilder()
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    private static RequestSpecBuilder baseBuilder() {
        return new RequestSpecBuilder()
                .setBaseUri(new ConfigReader().getRequiredProperty("api.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(OpenApiContract.validationFilter());
    }
}
