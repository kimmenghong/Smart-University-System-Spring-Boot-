package com.sums.university.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/** Reject the development catalog before Hibernate or startup runners can execute. */
public class TestDatabaseInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext context) {
        String url = context.getEnvironment().getProperty("spring.datasource.url", "");
        assertSafeUrl(url);
    }

    static void assertSafeUrl(String url) {
        if (url.toLowerCase(java.util.Locale.ROOT).contains("smart_university_db")) {
            throw new IllegalStateException("Tests must never target the development database; use the test profile or a disposable container.");
        }
    }
}
