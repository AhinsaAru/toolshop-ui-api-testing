package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** The spec's PaginatedProductResponse: one page of products plus the page counters. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductPage(
        @JsonProperty("current_page") Integer currentPage,
        @JsonProperty("per_page") Integer perPage,
        @JsonProperty("last_page") Integer lastPage,
        @JsonProperty("total") Integer total,
        @JsonProperty("data") List<ProductResponse> data) {
}
