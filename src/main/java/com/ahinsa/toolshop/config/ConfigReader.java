package com.ahinsa.toolshop.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/** Reads settings from system properties, environment variables or config.properties, in that order. */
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

    /**
     * Returns a setting. A system property (-Dcustomer.password=...) wins, then an environment
     * variable (CUSTOMER_PASSWORD), then config.properties. This lets CI inject secrets without a file.
     */
    public String getRequiredProperty(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Configuration property key must not be blank.");
        }

        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (isBlank(value)) {
            value = properties.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalArgumentException("Missing required configuration property: " + key);
        }
        return value.trim();
    }

    /**
     * Returns an optional setting, or the default when it is not set anywhere. Same lookup order as
     * getRequiredProperty, e.g. getProperty("headless", "false") is true in CI where HEADLESS=true.
     */
    public String getProperty(String key, String defaultValue) {
        try {
            return getRequiredProperty(key);
        } catch (IllegalArgumentException missing) {
            return defaultValue;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
