package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import com.ahinsa.toolshop.api.models.request.CartItemRequest;
import io.restassured.response.Response;

/** Provides API operations for carts. Carts are anonymous: no token is needed. */
public class CartClient {

    /** POST /carts: spec says 201 with the new cart's id. */
    public Response createCart() {
        return given().spec(SpecBuilder.requestSpec())
                .when().post("/carts");
    }

    /** POST /carts/{id}: adds a product, or updates it if it is already in the cart. */
    public Response addItem(String cartId, String productId, int quantity) {
        return given().spec(SpecBuilder.requestSpec())
                .pathParam("id", cartId)
                .body(new CartItemRequest(productId, quantity))
                .when().post("/carts/{id}");
    }

    /** GET /carts/{cartId}: spec says 200, or 404 for an unknown cart. */
    public Response getCart(String cartId) {
        return given().spec(SpecBuilder.requestSpec())
                .pathParam("cartId", cartId)
                .when().get("/carts/{cartId}");
    }

    /** PUT /carts/{cartId}/product/quantity: sets the quantity of a product already in the cart. */
    public Response updateQuantity(String cartId, String productId, int quantity) {
        return given().spec(SpecBuilder.requestSpec())
                .pathParam("cartId", cartId)
                .body(new CartItemRequest(productId, quantity))
                .when().put("/carts/{cartId}/product/quantity");
    }

    /** DELETE /carts/{cartId}/product/{productId}: spec says 204. */
    public Response removeProduct(String cartId, String productId) {
        return given().spec(SpecBuilder.requestSpec())
                .pathParam("cartId", cartId)
                .pathParam("productId", productId)
                .when().delete("/carts/{cartId}/product/{productId}");
    }
}
