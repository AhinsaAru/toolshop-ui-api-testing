package com.ahinsa.toolshop.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads non-secret application settings. */
public final class ConfigReader {
    private static final String CONFIG_FILE = "/config.properties";

    private final Properties properties = new Properties();

    public ConfigReader() {
        try (InputStream input = ConfigReader.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Missing required configuration file: " + CONFIG_FILE);
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read configuration file: " + CONFIG_FILE, exception);
        }
    }

    public String getRequiredProperty(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Configuration property key must not be blank.");
        }

        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required configuration property: " + key);
        }
        return value.trim();
    }
}
