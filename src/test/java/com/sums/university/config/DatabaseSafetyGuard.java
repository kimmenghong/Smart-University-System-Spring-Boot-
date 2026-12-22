package com.sums.university.config;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Explicit safeguard preventing destructive test execution against real development database.
 */
public final class DatabaseSafetyGuard {

    public static final String DEV_DB_NAME = "smart_university_db";
    public static final String DEV_DB_HOST = "localhost:3306";

    private DatabaseSafetyGuard() {}

    /**
     * Verifies that the active DataSource is NOT targeting the real development database.
     * Throws IllegalStateException immediately if a test attempts to connect to the real SUMS database.
     */
    public static void assertSafeTestDatabase(DataSource dataSource) {
        if (dataSource == null) {
            return;
        }
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String url = metaData != null ? metaData.getURL() : "";
            String catalog = connection.getCatalog();

            if ((catalog != null && catalog.equalsIgnoreCase(DEV_DB_NAME)) || (url != null && url.toLowerCase(java.util.Locale.ROOT).contains("/" + DEV_DB_NAME))) {
                throw new IllegalStateException(
                        "CRITICAL PRESERVATION SAFETY ABORT: An integration test attempted to connect to " +
                        "the development database '" + DEV_DB_NAME + "'! " +
                        "Destructive tests against the development database are strictly prohibited. " +
                        "Use isolated MySQL Testcontainers or safe in-memory fixtures."
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Database safety validation failed: " + ex.getMessage(), ex);
        }
    }
}
