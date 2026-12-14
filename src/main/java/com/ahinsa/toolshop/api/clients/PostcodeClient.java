package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import io.restassured.response.Response;

/**
 * Provides the address lookup the checkout uses. POST /invoices only accepts a billing address
 * that matches this lookup (known defect #25 documents the rule), so orders take their address from here.
 */
public class PostcodeClient {

    /** GET /postcode-lookup?country=..&postcode=..&house_number=.. */
    public Response lookup(String countryCode, String postcode, String houseNumber) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("country", countryCode)
                .queryParam("postcode", postcode)
                .queryParam("house_number", houseNumber)
                .when().get("/postcode-lookup");
    }
}
