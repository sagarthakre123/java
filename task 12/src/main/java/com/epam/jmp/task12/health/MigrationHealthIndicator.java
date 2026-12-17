package com.epam.jmp.task12.health;

import org.flywaydb.core.Flyway;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class MigrationHealthIndicator implements HealthIndicator {

    private final Flyway flyway;

    public MigrationHealthIndicator(Flyway flyway) {
        this.flyway = flyway;
    }

    @Override
    public Health health() {
        var current = flyway.info().current();
        if (current == null) {
            return Health.down().withDetail("migration", "No migration has been applied").build();
        }
        return Health.up().withDetail("currentMigration", current.getVersion().getVersion()).build();
    }
}
