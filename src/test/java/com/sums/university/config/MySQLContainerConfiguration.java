package com.sums.university.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MySQLContainer;

/**
 * Spring Boot Testcontainers configuration for disposable MySQL integration testing.
 * Automatically provisions an isolated MySQL container and registers dynamic datasource properties.
 */
@TestConfiguration(proxyBeanMethods = false)
public class MySQLContainerConfiguration {

    @Bean
    @ServiceConnection
    public MySQLContainer<?> mysqlContainer() {
        return new MySQLContainer<>("mysql:8.0")
                .withDatabaseName("sums_disposable_test_db")
                .withUsername("test_user")
                .withPassword("test_password");
    }
}
