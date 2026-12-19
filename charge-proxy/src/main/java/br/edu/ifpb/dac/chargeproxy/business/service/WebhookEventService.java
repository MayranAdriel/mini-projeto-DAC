package br.edu.ifpb.dac.chargeproxy.business.service;

import br.edu.ifpb.dac.chargeproxy.business.domain.ChargeHookEvent;
import br.edu.ifpb.dac.chargeproxy.business.domain.SystemChargeStatus;
import br.edu.ifpb.dac.chargeproxy.business.domain.WebhookNotificationCommand;
import br.edu.ifpb.dac.chargeproxy.business.exception.InvalidGatewayRequestException;
import br.edu.ifpb.dac.chargeproxy.business.observer.ChargeHookEventSubject;
import br.edu.ifpb.dac.chargeproxy.business.port.WebhookEventUseCase;
import br.edu.ifpb.dac.chargeproxy.business.port.WebhookTokenValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class WebhookEventService implements WebhookEventUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebhookEventService.class);

    private final WebhookTokenValidator tokenValidator;
    private final AsaasStatusTranslator statusTranslator;
    private final ChargeHookEventSubject hookEventSubject;

    public WebhookEventService(
            WebhookTokenValidator tokenValidator,
            AsaasStatusTranslator statusTranslator,
            ChargeHookEventSubject hookEventSubject
    ) {
        this.tokenValidator = tokenValidator;
        this.statusTranslator = statusTranslator;
        this.hookEventSubject = hookEventSubject;
    }

    @Override
    public void processWebhook(
            String authorizationHeader,
            String asaasAccessTokenHeader,
            WebhookNotificationCommand command
    ) {
        tokenValidator.validate(authorizationHeader, asaasAccessTokenHeader);

        if (command == null || isBlank(command.gatewayChargeId()) && isBlank(command.externalChargeId())) {
            throw new InvalidGatewayRequestException("Webhook payload must identify a payment");
        }

        if (command.billingType() != null
                && !command.billingType().isBlank()
                && !"PIX".equalsIgnoreCase(command.billingType().trim())) {
            LOGGER.info("Ignoring non-PIX webhook event for billingType={}", command.billingType());
            return;
        }

        Optional<SystemChargeStatus> translatedStatus = statusTranslator.translateWebhookEvent(
                command.rawEventType(),
                command.rawPaymentStatus()
        );

        if (translatedStatus.isEmpty()) {
            LOGGER.info("Webhook event {} did not map to a system status transition", command.rawEventType());
            return;
        }

        String eventId = isBlank(command.eventId()) ? UUID.randomUUID().toString() : command.eventId().trim();
        String occurredAt = isBlank(command.occurredAt()) ? Instant.now().toString() : command.occurredAt().trim();

        ChargeHookEvent hookEvent = new ChargeHookEvent(
                eventId,
                command.gatewayChargeId(),
                command.externalChargeId(),
                translatedStatus.get(),
                occurredAt
        );

        hookEventSubject.notifyObservers(hookEvent);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
