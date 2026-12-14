package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.clients.CartClient;
import com.ahinsa.toolshop.api.models.response.CartResponse;
import com.ahinsa.toolshop.api.models.response.ErrorResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import io.restassured.response.Response;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains API tests for the cart, using request chaining: create cart -> add item -> read / change it.
 * Each test creates its own cart, so tests do not share state.
 */
public class CartApiTests extends BaseApiTest {

    private static final String UNKNOWN_CART_ID = "01AAAAAAAAAAAAAAAAAAAAAAAA";

    private final CartClient cartClient = new CartClient();

    @Test(description = "Cart flow: create cart, add 2 of a product, read the cart back")
    public void addedProductIsInCart() {
        String productId = inStockProduct().id();
        String cartId = createCart();

        Response add = cartClient.addItem(cartId, productId, 2);
        Assert.assertEquals(add.statusCode(), 200, "Adding a product to the cart should return HTTP 200.");

        CartResponse cart = readCart(cartId);
        Assert.assertEquals(cart.id(), cartId, "GET /carts/{id} should return the requested cart.");
        Assert.assertEquals(cart.cartItems().size(), 1, "The cart should contain exactly one line.");
        Assert.assertEquals(cart.cartItems().get(0).productId(), productId, "The line should be the added product.");
        Assert.assertEquals(cart.cartItems().get(0).quantity(), Integer.valueOf(2), "The line quantity should be 2.");
    }

    @Test(description = "Cart: updating the quantity of a product in the cart")
    public void quantityCanBeUpdated() {
        String productId = inStockProduct().id();
        String cartId = createCart();
        cartClient.addItem(cartId, productId, 1);

        Response update = cartClient.updateQuantity(cartId, productId, 3);

        Assert.assertEquals(update.statusCode(), 200, "Updating the quantity should return HTTP 200.");
        CartResponse cart = readCart(cartId);
        Assert.assertEquals(cart.cartItems().get(0).quantity(), Integer.valueOf(3),
                "After the update the line quantity should be 3.");
    }

    @Test(description = "Cart: removing the only product leaves an empty cart")
    public void removedProductLeavesEmptyCart() {
        String productId = inStockProduct().id();
        String cartId = createCart();
        cartClient.addItem(cartId, productId, 1);

        Response remove = cartClient.removeProduct(cartId, productId);

        Assert.assertEquals(remove.statusCode(), 204, "Removing a product should return HTTP 204.");
        List<CartResponse.CartItem> items = readCart(cartId).cartItems();
        Assert.assertTrue(items == null || items.isEmpty(), "The cart should be empty, but contains: " + items);
    }

    @Test(description = "GET /carts/{id}: an unknown cart returns 404")
    public void unknownCartReturns404() {
        Response response = cartClient.getCart(UNKNOWN_CART_ID);

        Assert.assertEquals(response.statusCode(), 404, "An unknown cart id should return HTTP 404.");
        String message = response.as(ErrorResponse.class).message();
        Assert.assertTrue(message != null && !message.isBlank(), "The 404 body should contain a message.");
    }

    private String createCart() {
        Response response = cartClient.createCart();
        Assert.assertEquals(response.statusCode(), 201, "POST /carts should return HTTP 201.");
        String cartId = response.as(CartResponse.class).id();
        Assert.assertNotNull(cartId, "POST /carts should return the new cart's id.");
        return cartId;
    }

    private CartResponse readCart(String cartId) {
        Response response = cartClient.getCart(cartId);
        Assert.assertEquals(response.statusCode(), 200, "GET /carts/{id} should return HTTP 200.");
        return response.as(CartResponse.class);
    }
}
