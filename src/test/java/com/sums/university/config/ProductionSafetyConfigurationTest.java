package com.sums.university.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import static org.assertj.core.api.Assertions.*;

class ProductionSafetyConfigurationTest {
    private MockEnvironment valid() {
        MockEnvironment e = new MockEnvironment();
        e.setActiveProfiles("prod");
        return e.withProperty("spring.jpa.hibernate.ddl-auto", "validate")
                .withProperty("spring.datasource.url", "jdbc:mysql://mysql:3306/disposable_test")
                .withProperty("spring.datasource.username", "fixture_user")
                .withProperty("spring.datasource.password", "fixture-only-password")
                .withProperty("spring.mail.host", "smtp.example.test")
                .withProperty("sums.mail.from", "noreply@example.test")
                .withProperty("sums.mail.app-url", "https://sums.example.test")
                .withProperty("server.servlet.session.cookie.secure", "true");
    }
    @Test void acceptsExplicitSafeProductionSettings() {
        assertThatCode(() -> ProductionSafetyConfiguration.validate(valid())).doesNotThrowAnyException();
    }
    @Test void rejectsDemoProfileBeforeStartupCanSeedProduction() {
        var e = valid(); e.setActiveProfiles("prod", "demo");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).isInstanceOf(IllegalStateException.class).hasMessageContaining("cannot be combined");
    }
    @Test void rejectsAutomaticSchemaUpdates() {
        var e = valid().withProperty("spring.jpa.hibernate.ddl-auto", "update");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).hasMessageContaining("schema validation");
    }
    @Test void rejectsMissingPasswordWithoutPrintingOtherSettings() {
        var e = valid().withProperty("spring.datasource.password", "");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).hasMessage("Missing required production setting: spring.datasource.password");
    }
    @Test void rejectsInsecureExternalUrl() {
        var e = valid().withProperty("sums.mail.app-url", "http://sums.example.test");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).hasMessageContaining("HTTPS");
    }
    @Test void rejectsNonMysqlDatasource() {
        var e = valid().withProperty("spring.datasource.url", "jdbc:h2:mem:unexpected");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).hasMessageContaining("MySQL");
    }
    @Test void rejectsInsecureCookies() {
        var e = valid().withProperty("server.servlet.session.cookie.secure", "false");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).hasMessageContaining("cookies");
    }
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"create", "drop", "drop-and-create", "none"})
    void rejectsJpaSchemaActionOverrides(String action) {
        var e = valid().withProperty("spring.jpa.properties.jakarta.persistence.schema-generation.database.action", action);
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).isInstanceOf(IllegalStateException.class).hasMessageContaining("schema-generation");
    }
    @Test void rejectsNativeHibernateSchemaOverride() {
        var e = valid().withProperty("spring.jpa.properties.hibernate.hbm2ddl.auto", "create");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).isInstanceOf(IllegalStateException.class).hasMessageContaining("hbm2ddl");
    }
    @Test void rejectsJpaGenerateDdl() {
        var e = valid().withProperty("spring.jpa.generate-ddl", "true");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).isInstanceOf(IllegalStateException.class).hasMessageContaining("generate-ddl");
    }
    @Test void rejectsAutomaticSqlInitialization() {
        var e = valid().withProperty("spring.sql.init.mode", "always");
        assertThatThrownBy(() -> ProductionSafetyConfiguration.validate(e)).isInstanceOf(IllegalStateException.class).hasMessageContaining("SQL initialization");
    }
}
