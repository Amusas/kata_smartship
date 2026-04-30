package com.smartship.backend.health;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

@RestController
@RequestMapping("/health")
@Slf4j
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public ResponseEntity<HealthStatus> health() {
        // Estado de la aplicación (UP si la app responde)
        return ResponseEntity.ok(new HealthStatus("UP", Map.of()));
    }

    @GetMapping("/readiness")
    public ResponseEntity<HealthStatus> readiness() {
        // Verifica que la base de datos responda. Si la BD no está disponible, devuelve 503.
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1")) {

            boolean ok = rs.next();
            if (ok) {
                return ResponseEntity.ok(new HealthStatus("UP", Map.of("database", "UP")));
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(new HealthStatus("DOWN", Map.of("database", "NO_RESULT")));
            }
        } catch (Exception e) {
            log.error("Readiness check failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new HealthStatus("DOWN", Map.of("database", "DOWN", "error", e.getMessage())));
        }
    }

    public static record HealthStatus(String status, java.util.Map<String, String> details) {}
}
