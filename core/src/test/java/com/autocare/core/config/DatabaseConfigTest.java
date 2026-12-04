package com.autocare.core.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DatabaseConfigTest {
    @AfterEach
    void clearSystemProperties() {
        System.clearProperty("database.url");
        System.clearProperty("database.username");
        System.clearProperty("database.password");
    }

    @Test
    void readsDatabaseValuesFromSystemProperties() {
        System.setProperty("database.url", "jdbc:mariadb://localhost/testdb");
        System.setProperty("database.username", "test_user");
        System.setProperty("database.password", "test_password");

        assertEquals("jdbc:mariadb://localhost/testdb", DatabaseConfig.url());
        assertEquals("test_user", DatabaseConfig.username());
        assertEquals("test_password", DatabaseConfig.password());
    }
}
