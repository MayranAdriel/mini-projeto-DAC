package br.edu.ifpb.dac.chargeproxy.business.domain;

public record ChargeHookEvent(
        String eventId,
        String gatewayChargeId,
        String externalChargeId,
        SystemChargeStatus translatedStatus,
        String occurredAt
) {
}
