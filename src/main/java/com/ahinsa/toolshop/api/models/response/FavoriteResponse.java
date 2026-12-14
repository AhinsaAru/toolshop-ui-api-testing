package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** The spec's FavoriteResponse / FavoriteWithProductResponse: the favorite's id and its product. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FavoriteResponse(
        @JsonProperty("id") String id,
        @JsonProperty("product_id") String productId) {
}
