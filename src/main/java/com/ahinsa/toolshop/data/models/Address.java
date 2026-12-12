package com.ahinsa.toolshop.data.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents test address data, e.g. for the checkout billing step.
 * Country is the ISO code used by the site's country dropdown (e.g. "NL").
 */
public record Address(
        @JsonProperty("country") String countryCode,
        @JsonProperty("postal_code") String postalCode,
        @JsonProperty("house_number") String houseNumber,
        @JsonProperty("street") String street,
        @JsonProperty("city") String city,
        @JsonProperty("state") String state) {
}
