package br.edu.ifpb.dac.chargemanager.business.domain;

import br.edu.ifpb.dac.chargemanager.business.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Charge(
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

    public static Charge createPending(
            UUID customerId,
            BigDecimal amount,
            LocalDate dueDate,
            String description
    ) {
        if (customerId == null) {
            throw new BusinessRuleException("Customer ID is required");
        }
        BigDecimal normalizedAmount = validateAmount(amount);
        LocalDate validDueDate = validateDueDate(dueDate);
        String normalizedDescription = validateDescription(description);
        Instant now = Instant.now();

        return new Charge(
                UUID.randomUUID(),
                customerId,
                normalizedAmount,
                validDueDate,
                normalizedDescription,
                ChargeStatus.PENDING,
                null,
                null,
                null,
                null,
                now,
                now
        );
    }

    public Charge markRegistered(
            String gatewayChargeId,
            String pixCopyPaste,
            String pixQrCodeBase64,
            String invoiceUrl
    ) {
        if (!this.status.canTransitionTo(ChargeStatus.REGISTERED)) {
            throw new BusinessRuleException("Cannot register charge in status " + this.status);
        }
        if (gatewayChargeId == null || gatewayChargeId.isBlank()) {
            throw new BusinessRuleException("Gateway charge identifier is required");
        }
        return new Charge(
                this.id,
                this.customerId,
                this.amount,
                this.dueDate,
                this.description,
                ChargeStatus.REGISTERED,
                gatewayChargeId.trim(),
                pixCopyPaste,
                pixQrCodeBase64,
                invoiceUrl,
                this.createdAt,
                Instant.now()
        );
    }

    public Charge withUpdatedDetails(
            BigDecimal updatedAmount,
            LocalDate updatedDueDate,
            String updatedDescription,
            String refreshedPixCopyPaste,
            String refreshedPixQrCodeBase64,
            String refreshedInvoiceUrl
    ) {
        if (this.status.isTerminal()) {
            throw new BusinessRuleException("Cannot alter a charge with status " + this.status);
        }
        return new Charge(
                this.id,
                this.customerId,
                validateAmount(updatedAmount),
                validateDueDate(updatedDueDate),
                validateDescription(updatedDescription),
                this.status,
                this.gatewayChargeId,
                refreshedPixCopyPaste != null ? refreshedPixCopyPaste : this.pixCopyPaste,
                refreshedPixQrCodeBase64 != null ? refreshedPixQrCodeBase64 : this.pixQrCodeBase64,
                refreshedInvoiceUrl != null ? refreshedInvoiceUrl : this.invoiceUrl,
                this.createdAt,
                Instant.now()
        );
    }

    public Charge transitionTo(ChargeStatus targetStatus) {
        if (targetStatus == null) {
            throw new BusinessRuleException("Target charge status is required");
        }
        if (!this.status.canTransitionTo(targetStatus)) {
            throw new BusinessRuleException(
                    "Invalid status transition from " + this.status + " to " + targetStatus
            );
        }
        return new Charge(
                this.id,
                this.customerId,
                this.amount,
                this.dueDate,
                this.description,
                targetStatus,
                this.gatewayChargeId,
                this.pixCopyPaste,
                this.pixQrCodeBase64,
                this.invoiceUrl,
                this.createdAt,
                Instant.now()
        );
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Charge amount must be greater than zero");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static LocalDate validateDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new BusinessRuleException("Charge due date is required");
        }
        return dueDate;
    }

    private static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new BusinessRuleException("Charge description is required");
        }
        String trimmed = description.trim();
        if (trimmed.length() > 255) {
            throw new BusinessRuleException("Charge description must not exceed 255 characters");
        }
        return trimmed;
    }
}
