package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.pages.HomePage;
import com.ahinsa.toolshop.pages.ProductDetailsPage;
import com.ahinsa.toolshop.pages.components.ProductCardComponent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Contains UI tests for product search and filters. */
public class SearchAndFilterTests extends BaseUiTest {
    private final ConfigReader config = new ConfigReader();

    @Test(description = "SEARCH-001: Search for a matching product term")
    public void searchShowsOnlyMatchingProducts() {
        String term = "Pliers";
        HomePage homePage = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .searchFor(term);

        List<ProductCardComponent> results = homePage.getProductCards();

        Assert.assertEquals(homePage.getSearchedTerm(), term,
                "The results heading should repeat the searched term.");
        Assert.assertFalse(results.isEmpty(), "Searching '" + term + "' should return at least one product.");
        Assert.assertEquals(results.size(), homePage.getDisplayedResultCount(),
                "The 'N products found' text should match the number of product cards shown.");
        for (ProductCardComponent card : results) {
            Assert.assertTrue(card.getName().toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT)),
                    "Result '" + card.getName() + "' does not contain the search term '" + term + "'.");
        }
    }

    @Test(description = "FILTER-001: Filter products by category")
    public void categoryFilterShowsOnlyThatCategory() {
        String category = "Pliers";
        List<ProductCardComponent> results = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .filterByCategory(category)
                .getProductCards();

        Assert.assertFalse(results.isEmpty(), "Filtering by '" + category + "' should return at least one product.");
        // Names are not proof (e.g. "Bolt Cutters" is in Pliers), so check each product's category badge.
        List<String> detailUrls = results.stream().map(ProductCardComponent::getDetailsUrl).toList();
        for (String url : detailUrls) {
            ProductDetailsPage details = new ProductDetailsPage().open(url);
            Assert.assertEquals(details.getCategory(), category,
                    "Product '" + details.getProductName() + "' is not in the filtered category.");
        }
    }

    @Test(description = "FILTER-004: Price range set to its endpoints (BVA: 0 and 200)")
    public void fullPriceRangeShowsPricesWithinEndpoints() {
        HomePage homePage = new HomePage()
                .open(config.getRequiredProperty("base.url"))
                .selectFullPriceRange();

        int min = homePage.getPriceRangeMin();
        int max = homePage.getPriceRangeMax();
        List<ProductCardComponent> results = homePage.getProductCards();

        Assert.assertEquals(min, 0, "The lower price handle should be at the slider minimum.");
        Assert.assertEquals(max, 200, "The upper price handle should be at the slider maximum.");
        Assert.assertFalse(results.isEmpty(), "The full price range should show products.");
        for (ProductCardComponent card : results) {
            BigDecimal price = card.getPrice();
            Assert.assertTrue(price.compareTo(BigDecimal.valueOf(min)) >= 0
                            && price.compareTo(BigDecimal.valueOf(max)) <= 0,
                    "Product '" + card.getName() + "' costs " + price + ", outside the range " + min + "-" + max + ".");
        }
    }
}
