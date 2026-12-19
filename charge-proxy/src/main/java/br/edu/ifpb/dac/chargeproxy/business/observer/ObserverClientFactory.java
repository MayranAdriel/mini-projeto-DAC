package br.edu.ifpb.dac.chargeproxy.business.observer;

public interface ObserverClientFactory {

    ChargeHookEventObserver createObserver(String endpointUrl);
}
