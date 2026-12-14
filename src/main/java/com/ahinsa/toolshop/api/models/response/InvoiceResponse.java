package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/** The fields of the spec's InvoiceResponse that the tests use. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InvoiceResponse(
        @JsonProperty("id") String id,
        @JsonProperty("invoice_number") String invoiceNumber,
        @JsonProperty("total") BigDecimal total,
        @JsonProperty("invoicelines") List<InvoiceLine> invoiceLines) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InvoiceLine(
            @JsonProperty("product_id") String productId,
            @JsonProperty("quantity") Integer quantity) {
    }
}
