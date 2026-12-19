package br.edu.ifpb.dac.chargeproxy.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "webhook.security")
public record WebhookSecurityProperties(
        String authToken
) {
}
