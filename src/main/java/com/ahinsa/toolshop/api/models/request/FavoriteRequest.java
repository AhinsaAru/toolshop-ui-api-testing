package com.ahinsa.toolshop.api.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body of POST /favorites, as defined in the spec. */
public record FavoriteRequest(@JsonProperty("product_id") String productId) {
}
