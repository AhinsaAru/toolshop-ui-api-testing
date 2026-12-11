package com.ahinsa.toolshop.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Reads JSON test-data files from the classpath into typed objects. */
public final class JsonUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtil() {
    }

    /** Reads a JSON array, e.g. readList("/testdata/login-negative.json", LoginData.class). */
    public static <T> List<T> readList(String resourcePath, Class<T> type) {
        try (InputStream input = JsonUtil.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Test-data file not found on classpath: " + resourcePath);
            }
            CollectionType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, type);
            return MAPPER.readValue(input, listType);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to parse test-data file: " + resourcePath, exception);
        }
    }
}
