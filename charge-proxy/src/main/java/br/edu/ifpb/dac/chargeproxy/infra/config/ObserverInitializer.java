package br.edu.ifpb.dac.chargeproxy.infra.config;

import br.edu.ifpb.dac.chargeproxy.business.port.ChargeGatewayUseCase;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ObserverInitializer implements ApplicationRunner {

    private final ObserverProperties observerProperties;
    private final ChargeGatewayUseCase chargeGatewayUseCase;

    public ObserverInitializer(
            ObserverProperties observerProperties,
            ChargeGatewayUseCase chargeGatewayUseCase
    ) {
        this.observerProperties = observerProperties;
        this.chargeGatewayUseCase = chargeGatewayUseCase;
    }

    @Override
    public void run(ApplicationArguments args) {
        String defaultUrl = observerProperties.defaultManagerSoapUrl();
        if (defaultUrl != null && !defaultUrl.isBlank()) {
            chargeGatewayUseCase.subscribeObserver(defaultUrl.trim());
        }
    }
}
