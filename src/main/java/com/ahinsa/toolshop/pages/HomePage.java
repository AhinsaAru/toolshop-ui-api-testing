package com.ahinsa.toolshop.pages;

import com.ahinsa.toolshop.pages.components.FilterSidebarComponent;
import com.ahinsa.toolshop.pages.components.ProductCardComponent;
import java.util.List;
import org.openqa.selenium.By;

/** Represents the product-list home page, including search and filters. */
public class HomePage extends BasePage {
    private static final By FIRST_PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private static final By PRODUCT_CARDS = By.cssSelector("a[data-test^='product-']");
    private static final By SEARCH_INPUT = By.cssSelector("[data-test='search-query']");
    private static final By SEARCH_BUTTON = By.cssSelector("[data-test='search-submit']");
    private static final By SEARCH_TERM = By.cssSelector("[data-test='search-term']");
    private static final By RESULT_COUNT_TEXT = By.cssSelector("[data-test='search-caption'] ~ p");
    // The grid container gets these data-test values only once new results have arrived.
    private static final By SEARCH_COMPLETED = By.cssSelector("[data-test='search_completed']");
    private static final By FILTER_COMPLETED = By.cssSelector("[data-test='filter_completed']");
    // Matches the API call ".../products" or ".../products?..." but not image paths like ".../img/products/x.avif".
    private static final String PRODUCTS_API_REQUEST = "/products(\\?|$)";

    private final FilterSidebarComponent filters = new FilterSidebarComponent();

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        waitForPageReady(FIRST_PRODUCT_NAME);
        return this;
    }

    public String getFirstProductName() {
        return getText(FIRST_PRODUCT_NAME);
    }

    /** Clicks the product card with this exact name, like a shopper would. */
    public ProductDetailsPage openProduct(String productName) {
        ProductCardComponent card = getProductCards().stream()
                .filter(candidate -> candidate.getName().equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No product card named: " + productName));
        card.open();
        return new ProductDetailsPage().waitUntilLoaded();
    }

    public HomePage searchFor(String term) {
        enterText(SEARCH_INPUT, term);
        click(SEARCH_BUTTON);
        waitForPresent(SEARCH_COMPLETED);
        return this;
    }

    public HomePage filterByCategory(String categoryName) {
        filters.checkCategory(categoryName);
        waitForPresent(FILTER_COMPLETED);
        return this;
    }

    /** Sets both price handles to the slider limits; each move reloads the product grid. */
    public HomePage selectFullPriceRange() {
        reloadGridAfter(filters::movePriceMinToLowest);
        reloadGridAfter(filters::movePriceMaxToHighest);
        return this;
    }

    /** Raises the minimum price by one large slider step and waits for the filtered products. */
    public HomePage raiseMinimumPrice() {
        reloadGridAfter(filters::raisePriceMin);
        return this;
    }

    public int getPriceRangeMin() {
        return filters.getPriceMin();
    }

    public int getPriceRangeMax() {
        return filters.getPriceMax();
    }

    public String getSearchedTerm() {
        return getText(SEARCH_TERM);
    }

    /** Reads the number from the text "4 products found for 'Pliers'". */
    public int getDisplayedResultCount() {
        String text = getText(RESULT_COUNT_TEXT);
        return Integer.parseInt(text.replaceAll("^(\\d+).*$", "$1"));
    }

    public List<ProductCardComponent> getProductCards() {
        return waitForStableList(PRODUCT_CARDS).stream()
                .map(ProductCardComponent::new)
                .toList();
    }

    /**
     * The slider has no completion marker and Angular may reuse the same card elements,
     * so wait for the products API call that each slider move triggers to finish.
     */
    private void reloadGridAfter(Runnable action) {
        long requestsBefore = countCompletedRequests(PRODUCTS_API_REQUEST);
        action.run();
        waitForNewCompletedRequest(PRODUCTS_API_REQUEST, requestsBefore);
    }
}
