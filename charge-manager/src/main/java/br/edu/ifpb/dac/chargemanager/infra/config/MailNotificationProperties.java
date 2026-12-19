package br.edu.ifpb.dac.chargemanager.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification.mail")
public record MailNotificationProperties(
        boolean enabled,
        String senderAddress,
        boolean failOnDeliveryError
) {
}
