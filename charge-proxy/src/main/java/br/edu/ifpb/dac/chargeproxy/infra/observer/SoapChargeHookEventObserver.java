package br.edu.ifpb.dac.chargeproxy.infra.observer;

import br.edu.ifpb.dac.chargeproxy.business.domain.ChargeHookEvent;
import br.edu.ifpb.dac.chargeproxy.business.exception.GatewayIntegrationException;
import br.edu.ifpb.dac.chargeproxy.business.observer.ChargeHookEventObserver;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;

public class SoapChargeHookEventObserver implements ChargeHookEventObserver {

    private final String endpointUrl;
    private volatile ChargeManagerObserverSoapPort soapPort;

    public SoapChargeHookEventObserver(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    @Override
    public String endpointUrl() {
        return endpointUrl;
    }

    @Override
    public void onHookEvent(ChargeHookEvent event) {
        try {
            SoapHookEventMessage soapMessage = new SoapHookEventMessage(
                    event.eventId(),
                    event.gatewayChargeId(),
                    event.externalChargeId(),
                    event.translatedStatus().name(),
                    event.occurredAt()
            );
            resolvePort().onChargeHookEvent(soapMessage);
        } catch (Exception exception) {
            throw new GatewayIntegrationException(
                    "Failed to notify observer at " + endpointUrl + ": " + exception.getMessage(),
                    exception
            );
        }
    }

    private ChargeManagerObserverSoapPort resolvePort() {
        ChargeManagerObserverSoapPort currentPort = this.soapPort;
        if (currentPort != null) {
            return currentPort;
        }
        synchronized (this) {
            if (this.soapPort == null) {
                JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
                factory.setServiceClass(ChargeManagerObserverSoapPort.class);
                factory.setAddress(endpointUrl);
                this.soapPort = (ChargeManagerObserverSoapPort) factory.create();
            }
            return this.soapPort;
        }
    }
}
