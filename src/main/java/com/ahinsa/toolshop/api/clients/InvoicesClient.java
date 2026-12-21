package com.ahinsa.toolshop.api.clients;

import static io.restassured.RestAssured.given;

import com.ahinsa.toolshop.api.SpecBuilder;
import com.ahinsa.toolshop.api.models.request.GuestInvoiceRequest;
import com.ahinsa.toolshop.api.models.request.InvoiceRequest;
import io.restassured.response.Response;

/** Provides API operations for invoices (orders). All need the customer's token except the guest order. */
public class InvoicesClient {

    /** POST /invoices: places an order for the cart. Spec says 200 with the invoice. */
    public Response createInvoice(String token, InvoiceRequest order) {
        return given().spec(SpecBuilder.authSpec(token))
                .body(order)
                .when().post("/invoices");
    }

    /** POST /invoices/guest: places an order without an account, so no token is sent. Spec says 200. */
    public Response createGuestInvoice(GuestInvoiceRequest order) {
        return given().spec(SpecBuilder.requestSpec())
                .body(order)
                .when().post("/invoices/guest");
    }

    /** GET /invoices: the logged-in customer's invoices, paginated. */
    public Response listInvoices(String token) {
        return given().spec(SpecBuilder.authSpec(token))
                .when().get("/invoices");
    }

    /** GET /invoices/{invoiceId} */
    public Response getInvoice(String token, String invoiceId) {
        return given().spec(SpecBuilder.authSpec(token))
                .pathParam("invoiceId", invoiceId)
                .when().get("/invoices/{invoiceId}");
    }

    /** GET /invoices without a token: spec says 401. */
    public Response listInvoicesWithoutToken() {
        return given().spec(SpecBuilder.requestSpec())
                .when().get("/invoices");
    }
}
