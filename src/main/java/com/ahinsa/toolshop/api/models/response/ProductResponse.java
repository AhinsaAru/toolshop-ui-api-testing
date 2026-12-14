package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/** The fields of the spec's ProductResponse that the tests use. BigDecimal keeps prices exact. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductResponse(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("price") BigDecimal price,
        @JsonProperty("in_stock") Boolean inStock,
        @JsonProperty("brand") Ref brand,
        @JsonProperty("category") Ref category) {

    /** A brand or category inside a product: only id and name are needed. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ref(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name) {
    }
}
