package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 200 body of GET /postcode-lookup, as defined in the spec. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AddressLookupResponse(
        @JsonProperty("street") String street,
        @JsonProperty("house_number") String houseNumber,
        @JsonProperty("city") String city,
        @JsonProperty("state") String state,
        @JsonProperty("country") String country,
        @JsonProperty("postcode") String postcode) {
}
