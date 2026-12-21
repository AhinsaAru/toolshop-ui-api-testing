package com.ahinsa.toolshop.api;

import com.ahinsa.toolshop.api.clients.CartClient;
import com.ahinsa.toolshop.api.clients.InvoicesClient;
import com.ahinsa.toolshop.api.clients.PostcodeClient;
import com.ahinsa.toolshop.api.models.request.GuestInvoiceRequest;
import com.ahinsa.toolshop.api.models.request.InvoiceRequest;
import com.ahinsa.toolshop.api.models.response.AddressLookupResponse;
import com.ahinsa.toolshop.api.models.response.CartResponse;
import com.ahinsa.toolshop.api.models.response.InvoicePage;
import com.ahinsa.toolshop.api.models.response.InvoiceResponse;
import com.ahinsa.toolshop.api.models.response.ProductResponse;
import com.ahinsa.toolshop.base.BaseApiTest;
import com.ahinsa.toolshop.data.TestDataFactory;
import com.ahinsa.toolshop.data.models.Address;
import io.restassured.response.Response;
import java.math.BigDecimal;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Contains API tests for invoices. The order test chains four resources:
 * new customer -> cart -> add product -> postcode lookup -> invoice -> invoice detail / list.
 */
public class InvoicesApiTests extends BaseApiTest {

    private final CartClient cartClient = new CartClient();
    private final InvoicesClient invoicesClient = new InvoicesClient();
    private final PostcodeClient postcodeClient = new PostcodeClient();

    @Test(description = "Order flow: paying a cart by cash on delivery creates an invoice the customer can see")
    public void placingOrderCreatesInvoice() {
        String token = newCustomerToken();
        ProductResponse product = inStockProduct();
        String cartId = cartClient.createCart().as(CartResponse.class).id();
        Assert.assertEquals(cartClient.addItem(cartId, product.id(), 2).statusCode(), 200,
                "Setup: adding the product to the cart should return HTTP 200.");

        Response order = invoicesClient.createInvoice(token, InvoiceRequest.cashOnDelivery(billingAddress(), cartId));

        // The spec documents 200, the API returns 201 (known defect #25); both mean "created".
        Assert.assertTrue(order.statusCode() == 200 || order.statusCode() == 201,
                "Placing an order should succeed, but returned HTTP " + order.statusCode() + ": " + order.asString());
        InvoiceResponse invoice = order.as(InvoiceResponse.class);
        Assert.assertNotNull(invoice.id(), "The new invoice should have an id.");
        Assert.assertNotNull(invoice.invoiceNumber(), "The new invoice should have an invoice number.");
        BigDecimal expectedTotal = product.price().multiply(BigDecimal.valueOf(2));
        // compareTo, not equals: BigDecimal.equals would treat 19.0 and 19 as different.
        Assert.assertEquals(invoice.total().compareTo(expectedTotal), 0,
                "The total should be 2 x " + product.price() + " = " + expectedTotal + ", but was " + invoice.total());

        Response detail = invoicesClient.getInvoice(token, invoice.id());
        Assert.assertEquals(detail.statusCode(), 200, "GET /invoices/{id} for the new invoice should return HTTP 200.");
        InvoiceResponse stored = detail.as(InvoiceResponse.class);
        Assert.assertEquals(stored.invoiceLines().size(), 1, "The invoice should have one line.");
        Assert.assertEquals(stored.invoiceLines().get(0).productId(), product.id(), "The line should be the product.");
        Assert.assertEquals(stored.invoiceLines().get(0).quantity(), Integer.valueOf(2), "The line quantity should be 2.");

        InvoicePage list = invoicesClient.listInvoices(token).as(InvoicePage.class);
        Assert.assertTrue(list.data().stream().anyMatch(i -> i.id().equals(invoice.id())),
                "GET /invoices should list the new invoice " + invoice.invoiceNumber() + ".");
    }

    @Test(description = "GET /invoices/{id}: another customer cannot read the invoice (EP: not owner)")
    public void otherCustomerCannotReadInvoice() {
        String ownerToken = newCustomerToken();
        String otherToken = newCustomerToken();
        String cartId = cartClient.createCart().as(CartResponse.class).id();
        cartClient.addItem(cartId, inStockProduct().id(), 1);
        String invoiceId = invoicesClient
                .createInvoice(ownerToken, InvoiceRequest.cashOnDelivery(billingAddress(), cartId))
                .as(InvoiceResponse.class).id();
        // Control check: the invoice exists, so a 404 below can only mean "not yours".
        Assert.assertEquals(invoicesClient.getInvoice(ownerToken, invoiceId).statusCode(), 200,
                "The owner should be able to read the invoice (HTTP 200).");

        Response response = invoicesClient.getInvoice(otherToken, invoiceId);

        Assert.assertEquals(response.statusCode(), 404, "Another customer's invoice should return HTTP 404.");
        Assert.assertFalse(response.asString().contains("billing_"),
                "The response must not contain the owner's billing details.");
    }

    @Test(description = "Guest order: a cart can be paid by cash on delivery without an account")
    public void guestCanPlaceOrder() {
        ProductResponse product = inStockProduct();
        String cartId = cartClient.createCart().as(CartResponse.class).id();
        Assert.assertEquals(cartClient.addItem(cartId, product.id(), 2).statusCode(), 200,
                "Setup: adding the product to the cart should return HTTP 200.");
        InvoiceRequest details = InvoiceRequest.cashOnDelivery(billingAddress(), cartId);

        // newCustomer() only creates the data; the guest is never registered.
        Response order = invoicesClient.createGuestInvoice(
                GuestInvoiceRequest.of(details, TestDataFactory.newCustomer()));

        // The spec documents 200, the API returns 201 (known defect #25); both mean "created".
        Assert.assertTrue(order.statusCode() == 200 || order.statusCode() == 201,
                "A guest order should succeed, but returned HTTP " + order.statusCode() + ": " + order.asString());
        InvoiceResponse invoice = order.as(InvoiceResponse.class);
        Assert.assertNotNull(invoice.id(), "The guest invoice should have an id.");
        Assert.assertNotNull(invoice.invoiceNumber(), "The guest invoice should have an invoice number.");
        BigDecimal expectedTotal = product.price().multiply(BigDecimal.valueOf(2));
        Assert.assertEquals(invoice.total().compareTo(expectedTotal), 0,
                "The total should be 2 x " + product.price() + " = " + expectedTotal + ", but was " + invoice.total());
    }

    @Test(description = "GET /invoices: no token returns 401")
    public void invoicesWithoutTokenAreUnauthorized() {
        Response response = invoicesClient.listInvoicesWithoutToken();

        Assert.assertEquals(response.statusCode(), 401, "GET /invoices without a token should return HTTP 401.");
    }

    /** A billing address from the postcode lookup: the API rejects addresses that do not match it (#25). */
    private AddressLookupResponse billingAddress() {
        Address fictional = TestDataFactory.newAddress();
        Response lookup = postcodeClient.lookup(fictional.countryCode(), fictional.postalCode(), fictional.houseNumber());
        Assert.assertEquals(lookup.statusCode(), 200, "Setup: the postcode lookup should return HTTP 200.");
        return lookup.as(AddressLookupResponse.class);
    }
}
