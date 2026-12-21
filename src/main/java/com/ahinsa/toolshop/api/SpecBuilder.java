package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.HttpClientType;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds the shared request specifications for every API client: base URI, JSON headers and the
 * OpenAPI validation filter, so every response is checked against the spec without tests asking for it.
 */
public final class SpecBuilder {

    /**
     * Apache client instead of Rest Assured's default Java client. The server closes the connection after
     * every response and says so with "Connection: Upgrade, close". The Java client sometimes sends the next
     * request on that closed connection, which failed POST and DELETE calls at random
     * ("header parser received no bytes").
     */
    private static final RestAssuredConfig HTTP_CONFIG = RestAssuredConfig.config()
            .httpClient(HttpClientConfig.httpClientConfig().client(HttpClientType.APACHE5));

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
                .setConfig(HTTP_CONFIG)
                .setBaseUri(new ConfigReader().getRequiredProperty("api.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(OpenApiContract.validationFilter());
    }
}
