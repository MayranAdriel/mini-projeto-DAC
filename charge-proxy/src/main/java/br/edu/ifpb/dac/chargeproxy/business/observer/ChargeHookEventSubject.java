package br.edu.ifpb.dac.chargeproxy.business.observer;

import br.edu.ifpb.dac.chargeproxy.business.domain.ChargeHookEvent;

import java.util.List;

public interface ChargeHookEventSubject {

    void registerObserver(ChargeHookEventObserver observer);

    void removeObserver(String endpointUrl);

    List<String> listObserverEndpoints();

    void notifyObservers(ChargeHookEvent event);
}
