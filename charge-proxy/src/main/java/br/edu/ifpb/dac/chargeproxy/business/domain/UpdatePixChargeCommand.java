package br.edu.ifpb.dac.chargeproxy.business.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdatePixChargeCommand(
        String gatewayChargeId,
        BigDecimal amount,
        LocalDate dueDate,
        String description
) {
}
