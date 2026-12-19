package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import br.edu.ifpb.dac.chargeproxy.business.exception.GatewayIntegrationException;
import br.edu.ifpb.dac.chargeproxy.infra.config.AsaasProperties;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class AsaasFeignConfiguration {

    @Bean
    public RequestInterceptor asaasAuthRequestInterceptor(AsaasProperties properties) {
        return template -> {
            if (properties.key() != null && !properties.key().isBlank()) {
                template.header("access_token", properties.key().trim());
            }
            template.header("Accept", "application/json");
        };
    }

    @Bean
    public ErrorDecoder asaasErrorDecoder() {
        return (methodKey, response) -> {
            String details = "";
            if (response.body() != null) {
                try (InputStream stream = response.body().asInputStream()) {
                    details = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                } catch (IOException ignored) {
                    details = "Unable to read gateway response";
                }
            }
            return new GatewayIntegrationException(
                    "ASAAS error (" + response.status() + ") on " + methodKey + ": " + details
            );
        };
    }
}
