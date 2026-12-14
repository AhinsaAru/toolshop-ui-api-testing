package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import io.restassured.response.Response;

/**
 * Provides API operations for products (public endpoints, no token).
 * Query formats come from the spec: between=price,10,30 and sort=price,asc / name,desc.
 */
public class ProductsClient {

    /** GET /products?page=n */
    public Response listProducts(int page) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("page", page)
                .when().get("/products");
    }

    /** GET /products?between=price,min,max */
    public Response listProductsInPriceRange(int min, int max) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("between", "price," + min + "," + max)
                .when().get("/products");
    }

    /** GET /products?by_brand=id */
    public Response listProductsByBrand(String brandId) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("by_brand", brandId)
                .when().get("/products");
    }

    /** GET /products?sort=column,direction, e.g. sortedBy("price", "asc") */
    public Response listProductsSortedBy(String column, String direction) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("sort", column + "," + direction)
                .when().get("/products");
    }

    /** GET /products/search?q=term */
    public Response search(String term) {
        return given().spec(SpecBuilder.requestSpec())
                .queryParam("q", term)
                .when().get("/products/search");
    }

    /** GET /products/{productId}: spec says 200 with the product, 404 if unknown. */
    public Response getProduct(String productId) {
        return given().spec(SpecBuilder.requestSpec())
                .pathParam("productId", productId)
                .when().get("/products/{productId}");
    }
}
