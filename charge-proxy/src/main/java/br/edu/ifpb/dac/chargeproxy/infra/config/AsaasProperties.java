package br.edu.ifpb.dac.chargeproxy.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "asaas.api")
public record AsaasProperties(
        String baseUrl,
        String key
) {
}
