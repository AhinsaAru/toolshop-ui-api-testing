package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.clients.ProductsClient;
import com.ahinsa.toolshop.api.models.response.ErrorResponse;
import com.ahinsa.toolshop.api.models.response.ProductPage;
import com.ahinsa.toolshop.api.models.response.ProductResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import com.ahinsa.toolshop.utils.JsonSchemaUtil;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Contains API tests for products: list, detail, search, filters and sorting.
 * Ids are read from the live list first (request chaining), because the demo data is reseeded with new ids.
 * Every response is also checked against the OpenAPI spec by the filter in SpecBuilder.
 */
public class ProductsApiTests extends BaseApiTest {

    // A product whose id is well-formed but does not exist (ids are 26-character ULIDs).
    private static final String UNKNOWN_PRODUCT_ID = "01AAAAAAAAAAAAAAAAAAAAAAAA";

    private final ProductsClient productsClient = new ProductsClient();

    @Test(description = "GET /products: first page matches the product-page JSON schema")
    public void firstPageMatchesSchema() {
        Response response = productsClient.listProducts(1);

        Assert.assertEquals(response.statusCode(), 200, "GET /products should return HTTP 200.");
        List<String> schemaErrors = JsonSchemaUtil.validate("product-page.json", response.asString());
        Assert.assertTrue(schemaErrors.isEmpty(), "Product page should match product-page.json, but: " + schemaErrors);
        ProductPage page = response.as(ProductPage.class);
        Assert.assertEquals(page.currentPage(), Integer.valueOf(1), "The response should be page 1.");
        Assert.assertFalse(page.data().isEmpty(), "Page 1 should contain products.");
        Assert.assertTrue(page.data().size() <= page.perPage(),
                "A page should hold at most per_page (" + page.perPage() + ") products, but had " + page.data().size());
    }

    @Test(description = "GET /products/{id}: returns the product chosen from the list, matching the product schema")
    public void productDetailMatchesListEntry() {
        ProductResponse fromList = firstProductOnPageOne();

        Response response = productsClient.getProduct(fromList.id());

        Assert.assertEquals(response.statusCode(), 200, "GET /products/{id} for a listed product should return HTTP 200.");
        List<String> schemaErrors = JsonSchemaUtil.validate("product.json", response.asString());
        Assert.assertTrue(schemaErrors.isEmpty(), "Product should match product.json, but: " + schemaErrors);
        ProductResponse detail = response.as(ProductResponse.class);
        Assert.assertEquals(detail.id(), fromList.id(), "The detail should be for the requested id.");
        Assert.assertEquals(detail.name(), fromList.name(), "Name should be the same in the list and the detail.");
        Assert.assertEquals(detail.price(), fromList.price(), "Price should be the same in the list and the detail.");
    }

    @Test(description = "GET /products/{id}: an unknown id returns 404")
    public void unknownProductReturns404() {
        Response response = productsClient.getProduct(UNKNOWN_PRODUCT_ID);

        Assert.assertEquals(response.statusCode(), 404, "An unknown product id should return HTTP 404.");
        String message = response.as(ErrorResponse.class).message();
        Assert.assertTrue(message != null && !message.isBlank(), "The 404 body should contain a message.");
    }

    @Test(description = "GET /products/search: every result contains the search term")
    public void searchReturnsOnlyMatchingProducts() {
        String term = "pliers";

        Response response = productsClient.search(term);

        Assert.assertEquals(response.statusCode(), 200, "Search should return HTTP 200.");
        List<ProductResponse> results = response.as(ProductPage.class).data();
        Assert.assertFalse(results.isEmpty(), "Searching for '" + term + "' should find products.");
        results.forEach(product -> Assert.assertTrue(product.name().toLowerCase().contains(term),
                "Every search result should contain '" + term + "', but found: " + product.name()));
    }

    @Test(description = "GET /products?between=price,10,30: every product is priced within the range (BVA)")
    public void priceRangeFilterReturnsOnlyProductsInRange() {
        int min = 10;
        int max = 30;

        Response response = productsClient.listProductsInPriceRange(min, max);

        Assert.assertEquals(response.statusCode(), 200, "The price filter should return HTTP 200.");
        List<ProductResponse> products = response.as(ProductPage.class).data();
        Assert.assertFalse(products.isEmpty(), "Some products should cost between " + min + " and " + max + ".");
        products.forEach(product -> Assert.assertTrue(
                product.price().compareTo(BigDecimal.valueOf(min)) >= 0
                        && product.price().compareTo(BigDecimal.valueOf(max)) <= 0,
                product.name() + " costs " + product.price() + ", outside the range " + min + "-" + max + "."));
    }

    @Test(description = "GET /products?by_brand=id: every product belongs to that brand")
    public void brandFilterReturnsOnlyThatBrand() {
        ProductResponse.Ref brand = firstProductOnPageOne().brand();

        Response response = productsClient.listProductsByBrand(brand.id());

        Assert.assertEquals(response.statusCode(), 200, "The brand filter should return HTTP 200.");
        List<ProductResponse> products = response.as(ProductPage.class).data();
        Assert.assertFalse(products.isEmpty(), "Brand " + brand.name() + " should have products.");
        products.forEach(product -> Assert.assertEquals(product.brand().id(), brand.id(),
                product.name() + " should be from brand " + brand.name() + ", but is from " + product.brand().name()));
    }

    @DataProvider(name = "priceSortDirections")
    public Object[][] priceSortDirections() {
        return new Object[][] {{"asc"}, {"desc"}};
    }

    @Test(dataProvider = "priceSortDirections",
            description = "GET /products?sort=price,{direction}: prices are in the requested order")
    public void sortByPriceOrdersProducts(String direction) {
        Response response = productsClient.listProductsSortedBy("price", direction);

        Assert.assertEquals(response.statusCode(), 200, "Sorting should return HTTP 200.");
        List<BigDecimal> prices = response.as(ProductPage.class).data().stream().map(ProductResponse::price).toList();
        Assert.assertTrue(prices.size() > 1, "Need at least two products to check the order.");
        for (int i = 1; i < prices.size(); i++) {
            int comparison = prices.get(i - 1).compareTo(prices.get(i));
            boolean inOrder = direction.equals("asc") ? comparison <= 0 : comparison >= 0;
            Assert.assertTrue(inOrder, "Prices should be sorted " + direction + ", but were: " + prices);
        }
    }

    private ProductResponse firstProductOnPageOne() {
        Response response = productsClient.listProducts(1);
        Assert.assertEquals(response.statusCode(), 200, "Setup: GET /products should return HTTP 200.");
        return response.as(ProductPage.class).data().get(0);
    }
}
