package br.edu.ifpb.dac.chargeproxy.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "observer")
public record ObserverProperties(
        String defaultManagerSoapUrl
) {
}
