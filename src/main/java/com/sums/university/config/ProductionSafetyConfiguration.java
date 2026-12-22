package com.sums.university.config;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import java.net.URI;
import java.util.Arrays;
import java.util.Set;

/** Reject unsafe combinations before datasource creation or Hibernate schema management. */
@Configuration(proxyBeanMethods = false)
@Profile("prod")
public class ProductionSafetyConfiguration {
    @Bean
    static BeanFactoryPostProcessor productionSafetyCheck(Environment environment) {
        return beanFactory -> validate(environment);
    }

    static void validate(Environment environment) {
        Set<String> unsafe = Set.of("dev", "demo", "test", "testcontainers");
        if (Arrays.stream(environment.getActiveProfiles()).anyMatch(unsafe::contains)) {
            throw new IllegalStateException("Production cannot be combined with development, demo or test profiles.");
        }
        if (!"validate".equals(environment.getProperty("spring.jpa.hibernate.ddl-auto"))) {
            throw new IllegalStateException("Production requires Hibernate schema validation; automatic schema changes are prohibited.");
        }
        // Hibernate's native and Jakarta schema-generation settings can override ddl-auto.
        // Even Jakarta "none" can suppress validation, so keep that override absent.
        if (environment.getProperty("spring.jpa.properties.jakarta.persistence.schema-generation.database.action") != null) {
            throw new IllegalStateException("Production must not override Jakarta schema-generation.database.action; Hibernate validation is required.");
        }
        String nativeDdl = environment.getProperty("spring.jpa.properties.hibernate.hbm2ddl.auto");
        if (nativeDdl != null && !"validate".equals(nativeDdl)) {
            throw new IllegalStateException("Production hbm2ddl.auto must retain schema validation.");
        }
        if (environment.getProperty("spring.jpa.generate-ddl", Boolean.class, false)) {
            throw new IllegalStateException("Production generate-ddl must be disabled.");
        }
        if (!"never".equals(environment.getProperty("spring.sql.init.mode", "never"))) {
            throw new IllegalStateException("Production automatic SQL initialization must be disabled.");
        }
        if (!required(environment, "spring.datasource.url").startsWith("jdbc:mysql://")) {
            throw new IllegalStateException("Production requires an explicitly configured MySQL datasource.");
        }
        required(environment, "spring.datasource.username");
        required(environment, "spring.datasource.password");
        required(environment, "spring.mail.host");
        required(environment, "sums.mail.from");
        String appUrl = required(environment, "sums.mail.app-url");
        try {
            URI uri = URI.create(appUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Production APP_URL must be an absolute HTTPS URL without credentials, query or fragment.");
        }
        if (!environment.getProperty("server.servlet.session.cookie.secure", Boolean.class, false)) {
            throw new IllegalStateException("Production session cookies must be secure.");
        }
    }

    private static String required(Environment environment, String property) {
        String value = environment.getProperty(property);
        if (value == null || value.isBlank()) throw new IllegalStateException("Missing required production setting: " + property);
        return value;
    }
}
