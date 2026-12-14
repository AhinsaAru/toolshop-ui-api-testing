package com.ahinsa.toolshop.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** The spec's PaginatedInvoiceResponse: only the list of invoices is needed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InvoicePage(@JsonProperty("data") List<InvoiceResponse> data) {
}
