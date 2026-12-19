package br.edu.ifpb.dac.chargeproxy.business.domain;

public record WebhookNotificationCommand(
        String eventId,
        String rawEventType,
        String gatewayChargeId,
        String externalChargeId,
        String rawPaymentStatus,
        String billingType,
        String occurredAt
) {
}
