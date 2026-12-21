package com.ahinsa.toolshop.api;

import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.allOf;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.anyOf;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.isResponse;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.messageContainsRegexp;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.messageContainsSubstring;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.methodIs;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.pathContainsSubstring;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.responseStatusIs;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.model.Request;
import com.atlassian.oai.validator.model.SimpleResponse;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;
import com.atlassian.oai.validator.whitelist.ValidationErrorsWhitelist;
import com.atlassian.oai.validator.whitelist.rule.WhitelistRule;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.models.PathItem;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;

/**
 * Loads the Toolshop OpenAPI spec and builds the validators that check every API response against it.
 *
 * <p>The saved spec is OpenAPI 3.2.0, which the validator's parser cannot read yet. The copy given to the
 * validator is relabelled 3.1.0 and drops the HTTP QUERY operations (the only 3.2-only feature in the file;
 * no test uses them). The file on disk stays unchanged.
 */
public final class OpenApiContract {

    private static final String SPEC_RESOURCE = "/openapi/toolshop-openapi.json";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Known spec/API mismatches that are already reported. Everything else fails the call. */
    private static final ValidationErrorsWhitelist KNOWN_DEFECTS = ValidationErrorsWhitelist.create()
            .withRule("Known defect #18 api-favorites-post-returns-201-spec-says-200",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.POST), pathContainsSubstring("/favorites"),
                            responseStatusIs(201), messageContainsSubstring("Response status 201 not defined")))
            .withRule("Known defect #19 api-login-401-body-uses-error-not-message",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.POST), pathContainsSubstring("/users/login"),
                            responseStatusIs(401), messageContainsSubstring("'error' is not defined in the schema")))
            .withRule("Known defect #20 api-user-optional-fields-null-but-spec-says-string",
                    allOf(isResponse(), anyOf(pathContainsSubstring("/users/register"), pathContainsSubstring("/users/me")),
                            messageContainsSubstring("null found, string expected"),
                            anyOf(instancePointerStartsWith("/address/"), instancePointerStartsWith("/dob"))))
            .withRule("Known defect #23 api-product-detail-specs-not-documented",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.GET), pathContainsSubstring("/products/"),
                            messageContainsSubstring("property 'specs' is not defined in the schema")))
            .withRule("Known defect #27 api-product-co2-rating-null-but-spec-says-string",
                    // In a product itself (/co2_rating) or in a product list (/data/0/co2_rating), nowhere else.
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.GET), pathContainsSubstring("/products"),
                            messageContainsSubstring("null found, string expected"),
                            instancePointerMatches("(/data/\\d+)?/co2_rating")))
            .withRule("Known defect #24 api-cart-responses-differ-from-spec (GET cart fields)",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.GET), pathContainsSubstring("/carts/"),
                            messageContainsRegexp(
                                    "property '(additional_discount_percentage|lat|lng|cart_items)' is not defined")))
            .withRule("Known defect #24 api-cart-responses-differ-from-spec (quantity update body)",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.PUT), pathContainsSubstring("/product/quantity"),
                            messageContainsSubstring("property 'result' is not defined")))
            .withRule("Known defect #25 api-invoice-responses-differ-from-spec (POST returns 201)",
                    allOf(isResponse(), methodIs(PathItem.HttpMethod.POST), pathContainsSubstring("/invoices"),
                            responseStatusIs(201), messageContainsSubstring("Response status 201 not defined")))
            .withRule("Known defect #25 api-invoice-responses-differ-from-spec (body)",
                    allOf(isResponse(), pathContainsSubstring("/invoices"), anyOf(
                            allOf(messageContainsRegexp("null found, (number|string) expected"),
                                    // The same field in the invoice itself, in its lines, or in a list (/data/0/...).
                                    instancePointerMatches("(^|.*/)(additional_discount_percentage|status_message"
                                            + "|discount_percentage|discounted_price)$")),
                            messageContainsRegexp("property '(eco_discount_percentage|eco_discount_amount|payment)'"
                                    + " is not defined"))))
            .withRule("Known defect #21 api-422-body-not-documented",
                    allOf(isResponse(), responseStatusIs(422),
                            messageContainsSubstring("No response body is expected but one was found")));

    private static final String SPEC_JSON = loadValidatorCompatibleSpec();
    private static final OpenApiValidationFilter FILTER = new OpenApiValidationFilter(validator(KNOWN_DEFECTS));
    private static final OpenApiInteractionValidator STRICT = validator(ValidationErrorsWhitelist.create());

    private OpenApiContract() {
    }

    /** Filter for SpecBuilder: fails a call whose response breaks the spec, except for known defects. */
    public static OpenApiValidationFilter validationFilter() {
        return FILTER;
    }

    /** A validator with no known-defect exceptions, for contract tests that check those defects directly. */
    public static OpenApiInteractionValidator strictValidator() {
        return STRICT;
    }

    /**
     * Checks a response against the spec with no known-defect exceptions and returns every error,
     * e.g. strictViolations("GET", "/products/" + id, response). An empty list means the response matches.
     */
    public static List<String> strictViolations(String method, String path, io.restassured.response.Response response) {
        SimpleResponse.Builder builder = SimpleResponse.Builder.status(response.statusCode()).withBody(response.asString());
        String contentType = response.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            builder.withContentType(contentType);
        }
        return STRICT.validateResponse(path, Request.Method.valueOf(method), builder.build()).getMessages().stream()
                .filter(message -> message.getLevel() == ValidationReport.Level.ERROR)
                .map(message -> message.getMessage() + message.getContext()
                        .flatMap(context -> context.getPointers())
                        .map(pointers -> " at " + pointers.getInstance())
                        .orElse(""))
                .toList();
    }

    /**
     * Only responses are validated. Negative tests send invalid requests on purpose, so request
     * validation would reject exactly the calls those tests need to make.
     */
    private static OpenApiInteractionValidator validator(ValidationErrorsWhitelist whitelist) {
        return OpenApiInteractionValidator.createForInlineApiSpecification(SPEC_JSON)
                .withLevelResolver(LevelResolver.create()
                        .withLevel("validation.request", ValidationReport.Level.IGNORE)
                        .build())
                .withWhitelist(whitelist)
                .build();
    }

    /** Matches only messages about one part of the JSON body, e.g. "/address/", so a rule cannot hide other fields. */
    private static WhitelistRule instancePointerStartsWith(String prefix) {
        return (message, operation, request, response) -> message.getContext()
                .flatMap(context -> context.getPointers())
                .map(pointers -> pointers.getInstance().startsWith(prefix))
                .orElse(false);
    }

    /** Matches only messages whose JSON pointer fully matches the regex, e.g. a field name at any depth. */
    private static WhitelistRule instancePointerMatches(String regex) {
        return (message, operation, request, response) -> message.getContext()
                .flatMap(context -> context.getPointers())
                .map(pointers -> pointers.getInstance().matches(regex))
                .orElse(false);
    }

    private static String loadValidatorCompatibleSpec() {
        try (InputStream input = OpenApiContract.class.getResourceAsStream(SPEC_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("OpenAPI spec not found on classpath: " + SPEC_RESOURCE);
            }
            ObjectNode spec = (ObjectNode) MAPPER.readTree(input);
            spec.put("openapi", "3.1.0");
            Iterator<JsonNode> pathItems = spec.path("paths").elements();
            while (pathItems.hasNext()) {
                ((ObjectNode) pathItems.next()).remove("query");
            }
            return MAPPER.writeValueAsString(spec);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read OpenAPI spec: " + SPEC_RESOURCE, exception);
        }
    }
}
