package br.edu.ifpb.dac.chargemanager.infra.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Configuration
public class DatabaseConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConfiguration.class);

    @Bean
    public DataSource dataSource(DatabaseProperties properties) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.url());
        config.setUsername(properties.username());
        config.setPassword(properties.password());
        if (properties.driverClassName() != null && !properties.driverClassName().isBlank()) {
            config.setDriverClassName(properties.driverClassName());
        }
        config.setMaximumPoolSize(properties.maximumPoolSize() > 0 ? properties.maximumPoolSize() : 10);
        config.setInitializationFailTimeout(-1);
        config.setAutoCommit(true);

        HikariDataSource hikariDataSource = new HikariDataSource(config);
        waitForDatabaseReadiness(hikariDataSource, properties);
        runFlywayMigrations(hikariDataSource);
        return hikariDataSource;
    }

    private void waitForDatabaseReadiness(DataSource dataSource, DatabaseProperties properties) {
        int maxAttempts = properties.startupMaxAttempts() > 0 ? properties.startupMaxAttempts() : 20;
        long delayMs = properties.startupRetryDelayMs() > 0 ? properties.startupRetryDelayMs() : 1500L;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try (Connection connection = dataSource.getConnection()) {
                if (connection.isValid(3)) {
                    LOGGER.info("JDBC connection to database verified on attempt {}", attempt);
                    return;
                }
            } catch (SQLException exception) {
                if (attempt == maxAttempts) {
                    throw new IllegalStateException("Database did not become reachable after " + maxAttempts + " attempts", exception);
                }
                LOGGER.info("Waiting for database availability (attempt {}/{})...", attempt, maxAttempts);
                sleepQuietly(delayMs);
            }
        }
    }

    private void runFlywayMigrations(DataSource dataSource) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .baselineOnMigrate(true)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
