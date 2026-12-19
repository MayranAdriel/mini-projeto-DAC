package br.edu.ifpb.dac.chargeproxy.business.port;

public interface WebhookTokenValidator {

    void validate(String authorizationHeader, String asaasAccessTokenHeader);
}
