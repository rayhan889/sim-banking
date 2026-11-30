package com.rayhan889.simbanking.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import com.rayhan889.simbanking.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

class DatabaseConnectionTest extends PostgresIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate transactions;

    @Test
    void dataSourceHandsOutValidConnections() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
        }
    }

    @Test
    void runsQueries() {
        assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
    }

    @Test
    void connectsToPostgres18() {
        String version = jdbc.queryForObject("SHOW server_version", String.class);
        assertThat(version).startsWith("18");
    }

    @Test
    void defaultIsolationIsReadCommitted() {
        String isolation = jdbc.queryForObject("SHOW transaction_isolation", String.class);
        assertThat(isolation).isEqualTo("read committed");
    }

    @Test
    void storesTimestampsInUtc() {
        String zone = jdbc.queryForObject("SHOW timezone", String.class);
        assertThat(zone).isIn("UTC", "Etc/UTC");
    }

    @Test
    void failedStatementIsReportedAsDataAccessException() {
        assertThatThrownBy(() -> jdbc.queryForObject("SELECT * FROM table_that_does_not_exist", Integer.class))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void rollsBackTransactionOnFailure() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS tx_probe (id BIGINT PRIMARY KEY)");
        jdbc.execute("TRUNCATE tx_probe");
        assertThatThrownBy(() -> transactions.executeWithoutResult(status -> {
            jdbc.update("INSERT INTO tx_probe (id) VALUES (1)");
            throw new IllegalStateException("force rollback");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tx_probe", Long.class)).isZero();
        jdbc.execute("DROP TABLE tx_probe");
    }

    @Test
    void commitsTransactionOnSuccess() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS tx_probe (id BIGINT PRIMARY KEY)");
        jdbc.execute("TRUNCATE tx_probe");
        transactions.executeWithoutResult(status -> jdbc.update("INSERT INTO tx_probe (id) VALUES (1)"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tx_probe", Long.class)).isEqualTo(1L);
        jdbc.execute("DROP TABLE tx_probe");
    }
}
