package br.edu.ifpb.dac.chargeproxy.business.service;

import br.edu.ifpb.dac.chargeproxy.business.domain.SystemChargeStatus;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

@Component
public class AsaasStatusTranslator {

    public Optional<SystemChargeStatus> translateWebhookEvent(String rawEventType, String rawPaymentStatus) {
        if (rawEventType != null && !rawEventType.isBlank()) {
            String normalizedEvent = rawEventType.trim().toUpperCase(Locale.ROOT);
            switch (normalizedEvent) {
                case "PAYMENT_RECEIVED", "PAYMENT_CONFIRMED", "PAYMENT_RECEIVED_IN_CASH" -> {
                    return Optional.of(SystemChargeStatus.PAID);
                }
                case "PAYMENT_DELETED", "PAYMENT_REFUNDED", "PAYMENT_PARTIALLY_REFUNDED" -> {
                    return Optional.of(SystemChargeStatus.CANCELED);
                }
                case "PAYMENT_CREATED", "PAYMENT_OVERDUE", "PAYMENT_AWAITING_RISK_ANALYSIS", "PAYMENT_APPROVED_BY_RISK_ANALYSIS" -> {
                    return Optional.of(SystemChargeStatus.REGISTERED);
                }
                case "PAYMENT_UPDATED", "PAYMENT_RESTORED" -> {
                    return translatePaymentStatus(rawPaymentStatus)
                            .or(() -> Optional.of(SystemChargeStatus.REGISTERED));
                }
                default -> {
                    return translatePaymentStatus(rawPaymentStatus);
                }
            }
        }
        return translatePaymentStatus(rawPaymentStatus);
    }

    public Optional<SystemChargeStatus> translatePaymentStatus(String rawPaymentStatus) {
        if (rawPaymentStatus == null || rawPaymentStatus.isBlank()) {
            return Optional.empty();
        }
        String normalizedStatus = rawPaymentStatus.trim().toUpperCase(Locale.ROOT);
        return switch (normalizedStatus) {
            case "RECEIVED", "CONFIRMED", "RECEIVED_IN_CASH" -> Optional.of(SystemChargeStatus.PAID);
            case "DELETED", "REFUNDED", "REFUND_REQUESTED", "REFUND_IN_PROGRESS" -> Optional.of(SystemChargeStatus.CANCELED);
            case "PENDING", "OVERDUE", "AWAITING_RISK_ANALYSIS" -> Optional.of(SystemChargeStatus.REGISTERED);
            default -> Optional.empty();
        };
    }
}
