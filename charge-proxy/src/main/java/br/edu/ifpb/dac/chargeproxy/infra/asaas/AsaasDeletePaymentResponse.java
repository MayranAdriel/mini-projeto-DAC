package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AsaasDeletePaymentResponse(
        boolean deleted,
        String id
) {
}
