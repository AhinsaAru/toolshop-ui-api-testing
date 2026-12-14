package com.ahinsa.toolshop.utils;

import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Validates JSON against schema files in src/test/resources/schemas (JSON Schema 2020-12).
 * Returns the list of problems instead of asserting, so the assertion and its message stay in the test.
 */
public final class JsonSchemaUtil {

    private static final SchemaRegistry REGISTRY = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
    private static final Map<String, Schema> CACHE = new ConcurrentHashMap<>();

    private JsonSchemaUtil() {
    }

    /** E.g. validate("product-page.json", response.asString()); an empty list means the JSON is valid. */
    public static List<String> validate(String schemaFile, String json) {
        // Loaded from the classpath, so "$ref": "product.json" inside a schema resolves to the file next to it.
        Schema schema = CACHE.computeIfAbsent(schemaFile,
                file -> REGISTRY.getSchema(SchemaLocation.of("classpath:schemas/" + file)));
        List<Error> errors = schema.validate(json, InputFormat.JSON);
        return errors.stream().map(Error::toString).toList();
    }
}
