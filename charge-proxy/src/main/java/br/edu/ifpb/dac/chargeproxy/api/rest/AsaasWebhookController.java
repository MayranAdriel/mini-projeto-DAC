package br.edu.ifpb.dac.chargeproxy.api.rest;

import br.edu.ifpb.dac.chargeproxy.business.domain.WebhookNotificationCommand;
import br.edu.ifpb.dac.chargeproxy.business.port.WebhookEventUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class AsaasWebhookController {

    private final WebhookEventUseCase webhookEventUseCase;

    public AsaasWebhookController(WebhookEventUseCase webhookEventUseCase) {
        this.webhookEventUseCase = webhookEventUseCase;
    }

    @PostMapping("/asaas")
    public ResponseEntity<Map<String, Object>> receiveAsaasWebhook(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestHeader(value = "asaas-access-token", required = false) String asaasAccessTokenHeader,
            @RequestBody(required = false) AsaasWebhookPayload payload
    ) {
        AsaasWebhookPayload.PaymentDetails payment = payload != null ? payload.payment() : null;

        WebhookNotificationCommand command = payload == null ? null : new WebhookNotificationCommand(
                payload.id(),
                payload.event(),
                payment != null ? payment.id() : null,
                payment != null ? payment.externalReference() : null,
                payment != null ? payment.status() : null,
                payment != null ? payment.billingType() : null,
                payload.dateCreated()
        );

        webhookEventUseCase.processWebhook(authorizationHeader, asaasAccessTokenHeader, command);

        return ResponseEntity.ok(Map.of("received", true));
    }
}
