package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateChargeStatusRequest(
        @NotNull(message = "Status is required")
        ChargeStatus status
) {
}
