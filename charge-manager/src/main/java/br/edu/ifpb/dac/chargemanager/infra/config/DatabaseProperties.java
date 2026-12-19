package br.edu.ifpb.dac.chargemanager.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "database")
public record DatabaseProperties(
        String url,
        String username,
        String password,
        String driverClassName,
        int maximumPoolSize,
        int startupMaxAttempts,
        long startupRetryDelayMs
) {
}
