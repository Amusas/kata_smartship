package com.smartship.backend.health;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class HealthControllerTest {

    private final DataSource dataSource = mock(DataSource.class);
    private final HealthController controller = new HealthController(dataSource);

    @Test
    void healthReturnsUpWithoutCheckingDatabase() {
        ResponseEntity<HealthController.HealthStatus> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().status());
        verifyNoInteractions(dataSource);
    }

    @Test
    void readinessReturnsUpWhenDatabaseResponds() throws Exception {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery("SELECT 1")).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        ResponseEntity<HealthController.HealthStatus> response = controller.readiness();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().status());
        assertEquals("UP", response.getBody().details().get("database"));
    }

    @Test
    void readinessReturnsUnavailableWhenQueryHasNoResult() throws Exception {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery("SELECT 1")).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        ResponseEntity<HealthController.HealthStatus> response = controller.readiness();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().status());
        assertEquals("NO_RESULT", response.getBody().details().get("database"));
    }

    @Test
    void readinessReturnsUnavailableWhenDatabaseFails() throws Exception {
        when(dataSource.getConnection()).thenThrow(new RuntimeException("connection refused"));

        ResponseEntity<HealthController.HealthStatus> response = controller.readiness();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().status());
        assertEquals("DOWN", response.getBody().details().get("database"));
        assertEquals("connection refused", response.getBody().details().get("error"));
    }
}
