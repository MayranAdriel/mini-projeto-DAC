package br.edu.ifpb.dac.chargeproxy.business.observer;

import br.edu.ifpb.dac.chargeproxy.business.domain.ChargeHookEvent;

public interface ChargeHookEventObserver {

    String endpointUrl();

    void onHookEvent(ChargeHookEvent event);
}
