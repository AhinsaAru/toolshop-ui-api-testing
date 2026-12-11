package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds the shared request specification for every API client: base URI and JSON headers.
 * Phase 9 adds authentication and the OpenAPI validation filter here, so all clients get them at once.
 */
public final class SpecBuilder {

    private SpecBuilder() {
    }

    public static RequestSpecification requestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(new ConfigReader().getRequiredProperty("api.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }
}
