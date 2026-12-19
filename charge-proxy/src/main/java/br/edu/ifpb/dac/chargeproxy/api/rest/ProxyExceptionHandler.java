package br.edu.ifpb.dac.chargeproxy.api.rest;

import br.edu.ifpb.dac.chargeproxy.business.exception.GatewayIntegrationException;
import br.edu.ifpb.dac.chargeproxy.business.exception.InvalidGatewayRequestException;
import br.edu.ifpb.dac.chargeproxy.business.exception.UnauthorizedWebhookException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ProxyExceptionHandler {

    @ExceptionHandler(UnauthorizedWebhookException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(UnauthorizedWebhookException exception) {
        return buildError(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler(InvalidGatewayRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(InvalidGatewayRequestException exception) {
        return buildError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(GatewayIntegrationException.class)
    public ResponseEntity<Map<String, Object>> handleGatewayError(GatewayIntegrationException exception) {
        return buildError(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception exception) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message != null ? message : "Unexpected error",
                "timestamp", Instant.now().toString()
        ));
    }
}
