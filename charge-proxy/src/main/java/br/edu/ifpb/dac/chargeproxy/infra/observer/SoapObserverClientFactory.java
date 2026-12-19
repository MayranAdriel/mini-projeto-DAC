package br.edu.ifpb.dac.chargeproxy.infra.observer;

import br.edu.ifpb.dac.chargeproxy.business.observer.ChargeHookEventObserver;
import br.edu.ifpb.dac.chargeproxy.business.observer.ObserverClientFactory;
import org.springframework.stereotype.Component;

@Component
public class SoapObserverClientFactory implements ObserverClientFactory {

    @Override
    public ChargeHookEventObserver createObserver(String endpointUrl) {
        return new SoapChargeHookEventObserver(endpointUrl);
    }
}
