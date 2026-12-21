package com.ahinsa.toolshop.api.models.request;

import com.ahinsa.toolshop.data.models.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 * Body of POST /invoices/guest: the same fields as InvoiceRequest plus the guest's details, as in the spec.
 * JsonUnwrapped writes the order's fields at the top level instead of inside an "order" object.
 */
public record GuestInvoiceRequest(
        @JsonUnwrapped InvoiceRequest order,
        @JsonProperty("guest_email") String guestEmail,
        @JsonProperty("guest_first_name") String guestFirstName,
        @JsonProperty("guest_last_name") String guestLastName) {

    /** An order placed by someone who is not registered; only the name and email of the user are sent. */
    public static GuestInvoiceRequest of(InvoiceRequest order, User guest) {
        return new GuestInvoiceRequest(order, guest.email(), guest.firstName(), guest.lastName());
    }
}
