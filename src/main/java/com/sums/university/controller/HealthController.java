package com.sums.university.controller;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minimal unauthenticated probes; no database URLs, exceptions or account data are returned. */
@RestController
public class HealthController {
    private final DataSource dataSource;

    public HealthController(DataSource dataSource) { this.dataSource = dataSource; }

    @GetMapping("/health/live")
    public Map<String, String> live() { return Map.of("status", "UP"); }

    @GetMapping("/health/ready")
    public ResponseEntity<Map<String, String>> ready() {
        try (var connection = dataSource.getConnection()) {
            if (connection.isValid(2)) return ResponseEntity.ok(Map.of("status", "UP"));
        } catch (SQLException ex) {
            // Probe responses intentionally omit internal connection details.
        }
        return ResponseEntity.status(503).body(Map.of("status", "DOWN"));
    }
}
