package br.edu.ifpb.dac.chargeproxy.infra.security;

import br.edu.ifpb.dac.chargeproxy.business.exception.UnauthorizedWebhookException;
import br.edu.ifpb.dac.chargeproxy.business.port.WebhookTokenValidator;
import br.edu.ifpb.dac.chargeproxy.infra.config.WebhookSecurityProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class BearerWebhookTokenValidator implements WebhookTokenValidator {

    private static final String BEARER_PREFIX = "Bearer ";

    private final WebhookSecurityProperties properties;

    public BearerWebhookTokenValidator(WebhookSecurityProperties properties) {
        this.properties = properties;
    }

    @Override
    public void validate(String authorizationHeader, String asaasAccessTokenHeader) {
        String configuredToken = extractRawToken(properties.authToken());
        if (configuredToken == null || configuredToken.isBlank()) {
            throw new UnauthorizedWebhookException("Webhook security token is not configured");
        }

        String candidateToken = resolveCandidateToken(authorizationHeader, asaasAccessTokenHeader);
        if (candidateToken == null || !constantTimeEquals(configuredToken, candidateToken)) {
            throw new UnauthorizedWebhookException("Invalid or missing webhook authentication token");
        }
    }

    private String resolveCandidateToken(String authorizationHeader, String asaasAccessTokenHeader) {
        if (authorizationHeader != null && !authorizationHeader.isBlank()) {
            String trimmedAuth = authorizationHeader.trim();
            if (trimmedAuth.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
                String bearerValue = trimmedAuth.substring(BEARER_PREFIX.length()).trim();
                if (!bearerValue.isEmpty()) {
                    return bearerValue;
                }
            }
        }

        if (asaasAccessTokenHeader != null && !asaasAccessTokenHeader.isBlank()) {
            return extractRawToken(asaasAccessTokenHeader);
        }

        return null;
    }

    private String extractRawToken(String headerOrSecret) {
        if (headerOrSecret == null) {
            return null;
        }
        String trimmed = headerOrSecret.trim();
        if (trimmed.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return trimmed.substring(BEARER_PREFIX.length()).trim();
        }
        return trimmed;
    }

    private boolean constantTimeEquals(String expected, String actual) {
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] actualBytes = actual.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedBytes, actualBytes);
    }
}
