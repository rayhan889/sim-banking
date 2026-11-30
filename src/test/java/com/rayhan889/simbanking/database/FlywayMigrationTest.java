package com.rayhan889.simbanking.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.rayhan889.simbanking.PostgresIntegrationTest;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class FlywayMigrationTest extends PostgresIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Test
    void usesTheConfiguredMigrationLocation() {
        assertThat(flyway.getConfiguration().getLocations())
                .extracting(Object::toString)
                .contains("classpath:db/migration");
    }

    @Test
    void hasNoPendingOrFailedMigrations() {
        for (MigrationInfo migration : flyway.info().all()) {
            assertThat(migration.getState().isFailed()).isFalse();
        }
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    void validatesAppliedMigrationsAgainstTheClasspath() {
        flyway.validate();
    }

    @Test
    void cleanIsDisabled() {
        assertThat(flyway.getConfiguration().isCleanDisabled()).isTrue();
    }
}
