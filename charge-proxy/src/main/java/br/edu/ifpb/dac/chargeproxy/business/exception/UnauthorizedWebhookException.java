package br.edu.ifpb.dac.chargeproxy.business.exception;

public class UnauthorizedWebhookException extends RuntimeException {

    public UnauthorizedWebhookException(String message) {
        super(message);
    }
}
