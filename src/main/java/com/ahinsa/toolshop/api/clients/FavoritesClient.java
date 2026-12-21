package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import com.ahinsa.toolshop.api.models.request.FavoriteRequest;
import io.restassured.response.Response;

/** Provides API operations for a customer's favorites. All need the customer's token. */
public class FavoritesClient {

    /** POST /favorites: spec says 200 (the API returns 201: known defect #18). */
    public Response addFavorite(String token, String productId) {
        return given().spec(SpecBuilder.authSpec(token))
                .body(new FavoriteRequest(productId))
                .when().post("/favorites");
    }

    /** GET /favorites: the customer's favorites, each with its product. */
    public Response listFavorites(String token) {
        return given().spec(SpecBuilder.authSpec(token))
                .when().get("/favorites");
    }

    /** GET /favorites/{favoriteId}: spec says 200 with the favorite, 404 if not found. */
    public Response getFavorite(String token, String favoriteId) {
        return given().spec(SpecBuilder.authSpec(token))
                .pathParam("favoriteId", favoriteId)
                .when().get("/favorites/{favoriteId}");
    }

    /** DELETE /favorites/{favoriteId}: spec says 204. */
    public Response deleteFavorite(String token, String favoriteId) {
        return given().spec(SpecBuilder.authSpec(token))
                .pathParam("favoriteId", favoriteId)
                .when().delete("/favorites/{favoriteId}");
    }

    /** GET /favorites without a token: spec says 401. */
    public Response listFavoritesWithoutToken() {
        return given().spec(SpecBuilder.requestSpec())
                .when().get("/favorites");
    }
}
