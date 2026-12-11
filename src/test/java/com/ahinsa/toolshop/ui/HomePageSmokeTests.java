package com.ahinsa.toolshop.ui;

import com.ahinsa.toolshop.base.BaseUiTest;
import com.ahinsa.toolshop.config.ConfigReader;
import com.ahinsa.toolshop.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Verifies that the home page displays product content. */
public class HomePageSmokeTests extends BaseUiTest {
    @Test
    public void homePageDisplaysAProduct() {
        String baseUrl = new ConfigReader().getRequiredProperty("base.url");
        HomePage homePage = new HomePage().open(baseUrl);

        String productName = homePage.getFirstProductName();
        Assert.assertFalse(productName.isBlank(), "The home page should display a product name.");
    }
}
