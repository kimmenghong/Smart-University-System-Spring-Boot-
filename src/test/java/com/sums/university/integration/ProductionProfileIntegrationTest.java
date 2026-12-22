package com.sums.university.integration;

import com.sums.university.SmartUniversitySystemApplication;
import com.sums.university.config.DataInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import javax.sql.DataSource;
import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import static org.assertj.core.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class ProductionProfileIntegrationTest {
    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("sums_phase7_disposable").withUsername("fixture_user").withPassword("fixture-only-password");

    @Test
    void productionValidatesDisposableSchemaStartsWithoutDemoAccountsAndPreservesSecurity() throws Exception {
        String storage = Files.createTempDirectory("sums-prod-storage-").toString();
        String[] common = {
            "--server.port=0", "--spring.datasource.url=" + mysql.getJdbcUrl(),
            "--spring.datasource.username=" + mysql.getUsername(), "--spring.datasource.password=" + mysql.getPassword(),
            "--sums.storage.location=" + storage, "--spring.mail.host=smtp.example.test",
            "--sums.mail.from=noreply@example.test", "--sums.mail.app-url=https://sums.example.test",
            "--spring.main.banner-mode=off", "--logging.level.root=ERROR"
        };
        // Only this freshly created disposable database receives additive schema provisioning.
        // Production itself always validates; it does not create, drop, seed or update tables.
        try (var prepared = new SpringApplicationBuilder(SmartUniversitySystemApplication.class)
                .run(args(common, "--spring.profiles.active=dev", "--spring.jpa.hibernate.ddl-auto=update"))) {
            assertThat(prepared.getBeansOfType(DataInitializer.class)).isEmpty();
            exportEmptySchema(prepared.getBean(DataSource.class));
        }
        try (var prod = new SpringApplicationBuilder(SmartUniversitySystemApplication.class)
                .run(args(common, "--spring.profiles.active=prod", "--spring.jpa.hibernate.ddl-auto=validate"))) {
            assertThat(prod.getEnvironment().getActiveProfiles()).containsExactly("prod");
            assertThat(prod.getBeansOfType(DataInitializer.class)).isEmpty();
            var jdbc = new JdbcTemplate(prod.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class)).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM students", Long.class)).isZero();
            int port = ((WebServerApplicationContext) prod).getWebServer().getPort();
            var client = HttpClient.newHttpClient();
            String base = "http://127.0.0.1:" + port;
            var ready = client.send(HttpRequest.newBuilder(URI.create(base + "/health/ready")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(ready.statusCode()).isEqualTo(200);
            assertThat(ready.body()).isEqualTo("{\"status\":\"UP\"}");
            var login = client.send(HttpRequest.newBuilder(URI.create(base + "/login")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(login.statusCode()).isEqualTo(200);
            assertThat(login.headers().allValues("set-cookie").toString()).containsIgnoringCase("secure");
            var forbidden = client.send(HttpRequest.newBuilder(URI.create(base + "/login"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("username=unknown&password=fixture")).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(forbidden.statusCode()).isEqualTo(302);
            assertThat(forbidden.headers().firstValue("location").orElse("")).endsWith("/login?expired=true");
            String cookie = login.headers().allValues("set-cookie").stream()
                    .filter(c -> c.startsWith("SUMS_SESSION_ID=")).findFirst().orElseThrow().split(";", 2)[0];
            var csrfRejected = client.send(HttpRequest.newBuilder(URI.create(base + "/login"))
                    .header("Content-Type", "application/x-www-form-urlencoded").header("Accept", "application/json")
                    .header("Cookie", cookie)
                    .POST(HttpRequest.BodyPublishers.ofString("username=unknown&password=fixture")).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(csrfRejected.statusCode()).isEqualTo(403);
            var admin = client.send(HttpRequest.newBuilder(URI.create(base + "/admin/dashboard"))
                    .header("Accept", "application/json").GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(admin.statusCode()).isEqualTo(401);
            var home = client.send(HttpRequest.newBuilder(URI.create(base + "/")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(home.statusCode()).isEqualTo(200);
            assertThat(home.body()).contains("Aurelia");
        } finally {
            try (var paths = Files.walk(java.nio.file.Path.of(storage))) {
                for (var path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
    private void exportEmptySchema(DataSource source) throws Exception {
        var jdbc = new JdbcTemplate(source);
        var names = jdbc.queryForList("SELECT table_name FROM information_schema.tables WHERE table_schema=DATABASE() ORDER BY table_name", String.class);
        var pending = new java.util.LinkedHashMap<String, String>();
        for (String name : names) {
            String sql = (String) jdbc.queryForMap("SHOW CREATE TABLE `" + name + "`").get("Create Table");
            pending.put(name, sql.replaceAll(" AUTO_INCREMENT=\\d+", ""));
        }
        var output = new StringBuilder("-- AGU SUMS schema snapshot generated from the existing JPA model on disposable MySQL 8.0.\n-- NEW EMPTY DATABASES ONLY. No accounts or academic records are included.\n");
        var created = new java.util.HashSet<String>();
        while (!pending.isEmpty()) {
            boolean progress = false;
            var iterator = pending.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                var references = java.util.regex.Pattern.compile("REFERENCES `([^`]+)`").matcher(entry.getValue());
                boolean ready = true;
                while (references.find()) if (!references.group(1).equals(entry.getKey()) && !created.contains(references.group(1))) ready = false;
                if (ready) {
                    output.append(entry.getValue()).append(";\n\n");
                    created.add(entry.getKey()); iterator.remove(); progress = true;
                }
            }
            if (!progress) throw new IllegalStateException("Cyclic schema dependencies require reviewed provisioning.");
        }
        Files.writeString(java.nio.file.Path.of("target/phase7-schema.sql"), output);
    }

    private String[] args(String[] common, String... more) {
        return java.util.stream.Stream.concat(java.util.Arrays.stream(common), java.util.Arrays.stream(more)).toArray(String[]::new);
    }
}
