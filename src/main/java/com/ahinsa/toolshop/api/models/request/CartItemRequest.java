package com.ahinsa.toolshop.api.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body of POST /carts/{id} (add item) and PUT /carts/{cartId}/product/quantity, as defined in the spec. */
public record CartItemRequest(
        @JsonProperty("product_id") String productId,
        @JsonProperty("quantity") int quantity) {
}
