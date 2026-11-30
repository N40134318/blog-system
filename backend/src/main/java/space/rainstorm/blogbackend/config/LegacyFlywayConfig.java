package space.rainstorm.blogbackend.config;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.flyway.autoconfigure.FlywayConfigurationCustomizer;

/** Keep flattened fresh-install V1 intact; validate original V2-V5 only on legacy baselines. */
@Configuration
public class LegacyFlywayConfig {
    @Bean
    FlywayConfigurationCustomizer legacyHistoryValidation(DataSource source) {
        return config -> {
            try (var connection = source.getConnection(); var statement = connection.createStatement()) {
                try (var tables = statement.executeQuery("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='flyway_schema_history'")) {
                    tables.next(); if (tables.getInt(1) == 0) return;
                }
                try (var history = statement.executeQuery("SELECT COUNT(*) FROM flyway_schema_history WHERE version IN ('2','3','4','5') AND success=1")) {
                    history.next(); int count = history.getInt(1);
                    if (count == 4) config.locations("classpath:db/migration", "classpath:db/legacy-validation");
                    else if (count > 0) throw new IllegalStateException("Legacy migration history is incomplete; inspect before upgrading");
                }
            } catch (java.sql.SQLException e) {
                throw new IllegalStateException("Cannot inspect legacy Flyway history safely", e);
            }
        };
    }
}
