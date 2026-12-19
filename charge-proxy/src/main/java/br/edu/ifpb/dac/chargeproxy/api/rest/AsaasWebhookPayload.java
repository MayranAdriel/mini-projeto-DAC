package br.edu.ifpb.dac.chargeproxy.api.rest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AsaasWebhookPayload(
        String id,
        String event,
        String dateCreated,
        PaymentDetails payment
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentDetails(
            String id,
            String status,
            String billingType,
            String externalReference
    ) {
    }
}
