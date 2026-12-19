package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;

public interface ChargeHookObserverUseCase {

    void handleHookEvent(
            String eventId,
            String gatewayChargeId,
            String externalChargeId,
            ChargeStatus translatedStatus
    );
}
