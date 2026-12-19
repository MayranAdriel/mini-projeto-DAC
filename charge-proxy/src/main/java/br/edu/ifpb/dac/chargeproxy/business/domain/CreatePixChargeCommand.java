package br.edu.ifpb.dac.chargeproxy.business.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePixChargeCommand(
        String externalChargeId,
        String customerName,
        String customerEmail,
        String customerCpf,
        BigDecimal amount,
        LocalDate dueDate,
        String description
) {
}
