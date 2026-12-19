package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AsaasCreateCustomerRequest(
        String name,
        String email,
        String cpfCnpj
) {
}
