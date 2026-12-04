package com.autocare.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {
    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConfig() {
    }

    public static String url() {
        return getValue("DB_URL", "database.url");
    }

    public static String username() {
        return getValue("DB_USER", "database.username");
    }

    public static String password() {
        return getValue("DB_PASSWORD", "database.password");
    }

    private static String getValue(String environmentName, String propertyName) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String systemValue = System.getProperty(propertyName);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String configuredValue = PROPERTIES.getProperty(propertyName);
        if (configuredValue == null || configuredValue.isBlank()) {
            throw new IllegalStateException(
                "Missing database configuration: set " + environmentName
                    + " or -D" + propertyName
            );
        }
        return configuredValue;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load application.properties", exception);
        }
        return properties;
    }
}
