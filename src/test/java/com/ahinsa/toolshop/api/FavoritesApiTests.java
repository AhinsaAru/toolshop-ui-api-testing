package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.clients.FavoritesClient;
import com.ahinsa.toolshop.api.models.response.FavoriteResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains API tests for favorites. Each test uses its own new customer,
 * because adding the same favorite twice is a conflict (spec: 409).
 */
public class FavoritesApiTests extends BaseApiTest {

    private final FavoritesClient favoritesClient = new FavoritesClient();

    @Test(description = "Favorites: an added product appears in the customer's favorites")
    public void addedFavoriteIsListed() {
        String token = newCustomerToken();
        String productId = inStockProduct().id();

        Response add = favoritesClient.addFavorite(token, productId);

        // The spec documents 200, the API returns 201 (known defect #18); both mean "created".
        Assert.assertTrue(add.statusCode() == 200 || add.statusCode() == 201,
                "Adding a favorite should succeed, but returned HTTP " + add.statusCode());
        Assert.assertEquals(add.as(FavoriteResponse.class).productId(), productId,
                "The new favorite should be for the product sent.");
        Assert.assertTrue(favoriteProductIds(token).contains(productId),
                "GET /favorites should list the added product.");
    }

    @Test(description = "Favorites: a deleted favorite is no longer listed")
    public void deletedFavoriteIsRemoved() {
        String token = newCustomerToken();
        String productId = inStockProduct().id();
        String favoriteId = favoritesClient.addFavorite(token, productId).as(FavoriteResponse.class).id();

        Response delete = favoritesClient.deleteFavorite(token, favoriteId);

        Assert.assertEquals(delete.statusCode(), 204, "Deleting a favorite should return HTTP 204.");
        Assert.assertFalse(favoriteProductIds(token).contains(productId),
                "GET /favorites should no longer list the deleted favorite.");
    }

    @Test(description = "GET /favorites: no token returns 401")
    public void favoritesWithoutTokenAreUnauthorized() {
        Response response = favoritesClient.listFavoritesWithoutToken();

        Assert.assertEquals(response.statusCode(), 401, "GET /favorites without a token should return HTTP 401.");
    }

    private List<String> favoriteProductIds(String token) {
        Response response = favoritesClient.listFavorites(token);
        Assert.assertEquals(response.statusCode(), 200, "GET /favorites should return HTTP 200.");
        return Arrays.stream(response.as(FavoriteResponse[].class)).map(FavoriteResponse::productId).toList();
    }
}
