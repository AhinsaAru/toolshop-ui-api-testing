package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A cart. The spec documents only "id"; cart_items was read from a real GET /carts/{id} response.
 * POST /carts returns only the id, so cartItems is null there.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CartResponse(
        @JsonProperty("id") String id,
        @JsonProperty("cart_items") List<CartItem> cartItems) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CartItem(
            @JsonProperty("product_id") String productId,
            @JsonProperty("quantity") Integer quantity) {
    }
}
