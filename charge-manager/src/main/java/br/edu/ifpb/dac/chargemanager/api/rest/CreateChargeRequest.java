package br.edu.ifpb.dac.chargemanager.api.rest;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateChargeRequest(
        @NotNull(message = "Customer ID is required")
        UUID customerId,
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        BigDecimal amount,
        @NotNull(message = "Due date is required")
        LocalDate dueDate,
        @NotBlank(message = "Description is required")
        String description,
        Boolean registerInGateway
) {
    public boolean shouldRegisterInGateway() {
        return registerInGateway == null || registerInGateway;
    }
}
