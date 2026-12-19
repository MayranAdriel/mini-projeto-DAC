package br.edu.ifpb.dac.chargeproxy;

import br.edu.ifpb.dac.chargeproxy.api.soap.ChargeProxySoapPort;
import br.edu.ifpb.dac.chargeproxy.api.soap.SoapCreatePixChargeRequest;
import br.edu.ifpb.dac.chargeproxy.api.soap.SoapPixChargeResponse;
import br.edu.ifpb.dac.chargeproxy.infra.observer.ChargeManagerObserverSoapPort;
import br.edu.ifpb.dac.chargeproxy.infra.observer.SoapHookEventMessage;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.jws.WebService;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChargeProxyFlowTest {

    private static HttpServer fakeAsaasServer;
    private static final List<SoapHookEventMessage> receivedEvents = new CopyOnWriteArrayList<>();

    @LocalServerPort
    private int proxyPort;

    @Autowired
    private TestRestTemplate restClient;

    @WebService(
            serviceName = "ChargeManagerObserverService",
            portName = "ChargeManagerObserverPort",
            targetNamespace = "http://soap.dac.ifpb.edu.br/observer",
            endpointInterface = "br.edu.ifpb.dac.chargeproxy.infra.observer.ChargeManagerObserverSoapPort"
    )
    public static class RecordingObserverEndpoint implements ChargeManagerObserverSoapPort {
        @Override
        public boolean onChargeHookEvent(SoapHookEventMessage event) {
            receivedEvents.add(event);
            return true;
        }
    }

    @TestConfiguration
    static class TestObserverSoapConfig {
        @Bean
        public Endpoint testObserverEndpoint(Bus bus) {
            EndpointImpl endpoint = new EndpointImpl(bus, new RecordingObserverEndpoint());
            endpoint.publish("/test-observer");
            return endpoint;
        }
    }

    @BeforeAll
    static void startExternalStubs() throws Exception {
        fakeAsaasServer = HttpServer.create(new InetSocketAddress(0), 0);
        fakeAsaasServer.createContext("/v3/customers", exchange ->
                writeJson(exchange, 200, "{\"id\":\"cus_sandbox_1\",\"name\":\"Ana\"}")
        );
        fakeAsaasServer.createContext("/v3/payments/pay_pix_99/pixQrCode", exchange ->
                writeJson(exchange, 200, "{\"payload\":\"000201PIX\",\"encodedImage\":\"BASE64IMG\"}")
        );
        fakeAsaasServer.createContext("/v3/payments/pay_pix_99", exchange -> {
            if ("DELETE".equals(exchange.getRequestMethod())) {
                writeJson(exchange, 200, "{\"deleted\":true,\"id\":\"pay_pix_99\"}");
            } else {
                writeJson(exchange, 200, "{\"id\":\"pay_pix_99\",\"status\":\"PENDING\",\"invoiceUrl\":\"https://sandbox.asaas.com/i/99\"}");
            }
        });
        fakeAsaasServer.createContext("/v3/payments", exchange ->
                writeJson(exchange, 200, "{\"id\":\"pay_pix_99\",\"status\":\"PENDING\",\"invoiceUrl\":\"https://sandbox.asaas.com/i/99\"}")
        );
        fakeAsaasServer.start();
    }

    @AfterAll
    static void stopExternalStubs() {
        if (fakeAsaasServer != null) {
            fakeAsaasServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("asaas.api.base-url", () -> "http://127.0.0.1:" + fakeAsaasServer.getAddress().getPort() + "/v3");
        registry.add("asaas.api.key", () -> "sandbox-test-key");
        registry.add("webhook.security.auth-token", () -> "test-bearer-secret");
        registry.add("observer.default-manager-soap-url", () -> "");
    }

    @Test
    void shouldCreateCancelViaSoapAndPropagateAuthenticatedWebhookToObserver() {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(ChargeProxySoapPort.class);
        factory.setAddress("http://127.0.0.1:" + proxyPort + "/ws/charges");
        ChargeProxySoapPort soapClient = (ChargeProxySoapPort) factory.create();

        soapClient.subscribeObserver("http://127.0.0.1:" + proxyPort + "/ws/test-observer");

        SoapCreatePixChargeRequest createReq = new SoapCreatePixChargeRequest();
        createReq.setExternalChargeId("ext-101");
        createReq.setCustomerName("Ana Lima");
        createReq.setCustomerEmail("ana@example.org");
        createReq.setCustomerCpf("00000000191");
        createReq.setAmount(new BigDecimal("85.50"));
        createReq.setDueDate("2027-03-10");
        createReq.setDescription("Assinatura PIX");

        SoapPixChargeResponse created = soapClient.createPixCharge(createReq);
        assertThat(created.getGatewayChargeId()).isEqualTo("pay_pix_99");
        assertThat(created.getStatus()).isEqualTo("REGISTERED");
        assertThat(created.getPixCopyPaste()).isEqualTo("000201PIX");

        HttpHeaders badHeaders = new HttpHeaders();
        badHeaders.setContentType(MediaType.APPLICATION_JSON);
        badHeaders.setBearerAuth("wrong-token");
        ResponseEntity<Map> rejected = restClient.postForEntity(
                "/api/webhooks/asaas",
                new HttpEntity<>("{\"id\":\"evt_1\",\"event\":\"PAYMENT_RECEIVED\",\"payment\":{\"id\":\"pay_pix_99\",\"billingType\":\"PIX\"}}", badHeaders),
                Map.class
        );
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        HttpHeaders validHeaders = new HttpHeaders();
        validHeaders.setContentType(MediaType.APPLICATION_JSON);
        validHeaders.setBearerAuth("test-bearer-secret");
        ResponseEntity<Map> accepted = restClient.postForEntity(
                "/api/webhooks/asaas",
                new HttpEntity<>("{\"id\":\"evt_2\",\"event\":\"PAYMENT_RECEIVED\",\"payment\":{\"id\":\"pay_pix_99\",\"externalReference\":\"ext-101\",\"status\":\"RECEIVED\",\"billingType\":\"PIX\"}}", validHeaders),
                Map.class
        );
        assertThat(accepted.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(receivedEvents).hasSize(1);
        assertThat(receivedEvents.get(0).getStatus()).isEqualTo("PAID");
        assertThat(receivedEvents.get(0).getGatewayChargeId()).isEqualTo("pay_pix_99");

        var canceled = soapClient.cancelPixCharge("pay_pix_99");
        assertThat(canceled.isCanceled()).isTrue();
    }

    private static void writeJson(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
