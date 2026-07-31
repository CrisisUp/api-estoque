package dev.cristiano.estoque.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Health;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DatabaseHealthIndicatorTest {

    @Test
    void health_ShouldReturnUpWhenDatabaseResponds() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject("SELECT CURRENT_TIMESTAMP", Timestamp.class)).thenReturn(Timestamp.valueOf("2024-01-01 10:00:00"));

        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator(jdbcTemplate);

        Health health = indicator.health();

        assertTrue(health.getStatus().getCode().equals("UP"));
        assertEquals("PostgreSQL", health.getDetails().get("database"));
        assertEquals("2024-01-01T13:00:00Z", health.getDetails().get("timestamp"));
    }

    @Test
    void health_ShouldReturnDownWhenQueryFails() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject("SELECT CURRENT_TIMESTAMP", Timestamp.class)).thenThrow(new RuntimeException("db down"));

        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator(jdbcTemplate);

        Health health = indicator.health();

        assertTrue(health.getStatus().getCode().equals("DOWN"));
        assertEquals("PostgreSQL", health.getDetails().get("database"));
        assertEquals("db down", health.getDetails().get("error"));
    }
}
