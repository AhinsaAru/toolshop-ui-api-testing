package com.ahinsa.toolshop.api.models.request;

import com.ahinsa.toolshop.api.models.response.AddressLookupResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Body of POST /invoices (place an order): the spec's required billing fields, payment and cart. */
public record InvoiceRequest(
        @JsonProperty("billing_street") String billingStreet,
        @JsonProperty("billing_city") String billingCity,
        @JsonProperty("billing_state") String billingState,
        @JsonProperty("billing_country") String billingCountry,
        @JsonProperty("billing_postal_code") String billingPostalCode,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonProperty("payment_details") Map<String, String> paymentDetails,
        @JsonProperty("cart_id") String cartId) {

    /**
     * Cash on delivery (the spec's CashOnDeliveryDetails is an empty object) to the address the postcode
     * lookup returned. The API rejects billing addresses that do not match the lookup.
     */
    public static InvoiceRequest cashOnDelivery(AddressLookupResponse billing, String cartId) {
        return new InvoiceRequest(billing.street(), billing.city(), billing.state(), billing.country(),
                billing.postcode(), "cash-on-delivery", Map.of(), cartId);
    }
}
