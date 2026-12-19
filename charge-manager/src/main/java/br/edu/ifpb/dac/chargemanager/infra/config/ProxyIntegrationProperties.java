package br.edu.ifpb.dac.chargemanager.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "proxy")
public record ProxyIntegrationProperties(
        String soapUrl,
        String selfObserverSoapUrl,
        boolean autoSubscribeOnStartup
) {
}
