package br.edu.ifpb.dac.chargemanager.infra.config;

import br.edu.ifpb.dac.chargemanager.business.port.ChargeProxyGatewayPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ProxyObserverSubscriptionInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProxyObserverSubscriptionInitializer.class);

    private final ProxyIntegrationProperties properties;
    private final ChargeProxyGatewayPort gatewayPort;

    public ProxyObserverSubscriptionInitializer(
            ProxyIntegrationProperties properties,
            ChargeProxyGatewayPort gatewayPort
    ) {
        this.properties = properties;
        this.gatewayPort = gatewayPort;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.autoSubscribeOnStartup()
                || properties.selfObserverSoapUrl() == null
                || properties.selfObserverSoapUrl().isBlank()) {
            return;
        }

        Thread subscriptionThread = Thread.ofVirtual().name("observer-subscriber").start(() -> {
            String callbackUrl = properties.selfObserverSoapUrl().trim();
            for (int attempt = 1; attempt <= 15; attempt++) {
                try {
                    gatewayPort.subscribeObserver(callbackUrl);
                    LOGGER.info("Registered Charge Manager as SOAP Observer on Charge Proxy: {}", callbackUrl);
                    return;
                } catch (Exception exception) {
                    LOGGER.info("Waiting for Charge Proxy SOAP availability to subscribe observer (attempt {}/15)...", attempt);
                    try {
                        Thread.sleep(2000L);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            LOGGER.warn("Could not auto-subscribe observer on Charge Proxy after 15 attempts");
        });
    }
}
