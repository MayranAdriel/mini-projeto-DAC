package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AsaasPaymentResponse(
        String id,
        String customer,
        String billingType,
        BigDecimal value,
        String dueDate,
        String status,
        String description,
        String externalReference,
        String invoiceUrl
) {
}
