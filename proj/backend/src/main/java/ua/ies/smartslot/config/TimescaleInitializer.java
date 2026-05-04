package ua.ies.smartslot.config;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class TimescaleInitializer {

    private final JdbcTemplate jdbcTemplate;

    public TimescaleInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS timescaledb");
        jdbcTemplate.execute("""
            SELECT create_hypertable('occupancy_event', 'time', if_not_exists => TRUE)
        """);
    }
}