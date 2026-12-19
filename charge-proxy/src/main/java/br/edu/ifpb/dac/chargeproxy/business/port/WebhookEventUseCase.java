package br.edu.ifpb.dac.chargeproxy.business.port;

import br.edu.ifpb.dac.chargeproxy.business.domain.WebhookNotificationCommand;

public interface WebhookEventUseCase {

    void processWebhook(
            String authorizationHeader,
            String asaasAccessTokenHeader,
            WebhookNotificationCommand command
    );
}
