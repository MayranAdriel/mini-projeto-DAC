package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ChargeResponse(
        UUID id,
        UUID customerId,
        BigDecimal amount,
        LocalDate dueDate,
        String description,
        ChargeStatus status,
        String gatewayChargeId,
        String pixCopyPaste,
        String pixQrCodeBase64,
        String invoiceUrl,
        Instant createdAt,
        Instant updatedAt
) {
    public static ChargeResponse fromDomain(Charge charge) {
        return new ChargeResponse(
                charge.id(),
                charge.customerId(),
                charge.amount(),
                charge.dueDate(),
                charge.description(),
                charge.status(),
                charge.gatewayChargeId(),
                charge.pixCopyPaste(),
                charge.pixQrCodeBase64(),
                charge.invoiceUrl(),
                charge.createdAt(),
                charge.updatedAt()
        );
    }
}
