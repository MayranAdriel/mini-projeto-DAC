package br.edu.ifpb.dac.chargeproxy.business.exception;

public class InvalidGatewayRequestException extends RuntimeException {

    public InvalidGatewayRequestException(String message) {
        super(message);
    }
}
