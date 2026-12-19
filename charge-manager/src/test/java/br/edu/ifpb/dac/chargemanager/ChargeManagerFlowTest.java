package br.edu.ifpb.dac.chargemanager;

import br.edu.ifpb.dac.chargemanager.api.rest.*;
import br.edu.ifpb.dac.chargemanager.api.soap.ChargeManagerObserverSoapPort;
import br.edu.ifpb.dac.chargemanager.api.soap.SoapHookEventMessage;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import br.edu.ifpb.dac.chargemanager.infra.soap.*;
import jakarta.jws.WebService;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.URI;
import java.time.LocalDate;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class ChargeManagerFlowTest {

    private static int fixedPort;
    private static final AtomicInteger gatewaySeq = new AtomicInteger(100);

    @LocalServerPort
    private int managerPort;

    @Autowired
    private TestRestTemplate restClient;

    @Autowired
    private TransactionManager transactionManager;

    @Autowired
    private CustomerRepository customerRepository;

    @MockBean
    private JavaMailSender mailSender;

    @WebService(
            serviceName = "ChargeProxyService",
            portName = "ChargeProxyPort",
            targetNamespace = "http://soap.dac.ifpb.edu.br/proxy",
            endpointInterface = "br.edu.ifpb.dac.chargemanager.infra.soap.ChargeProxySoapPort"
    )
    public static class StubChargeProxyEndpoint implements ChargeProxySoapPort {

        @Override
        public SoapPixChargeResponse createPixCharge(SoapCreatePixChargeRequest request) {
            SoapPixChargeResponse res = new SoapPixChargeResponse();
            res.setGatewayChargeId("pay_stub_" + gatewaySeq.incrementAndGet());
            res.setStatus("REGISTERED");
            res.setPixCopyPaste("000201STUBPIX");
            res.setPixQrCodeBase64("STUBQR64");
            res.setInvoiceUrl("https://sandbox.asaas.com/i/stub");
            return res;
        }

        @Override
        public SoapPixChargeResponse updatePixCharge(SoapUpdatePixChargeRequest request) {
            SoapPixChargeResponse res = new SoapPixChargeResponse();
            res.setGatewayChargeId(request.getGatewayChargeId());
            res.setStatus("REGISTERED");
            res.setPixCopyPaste("000201UPDATEDPIX");
            res.setPixQrCodeBase64("UPDATEDQR64");
            res.setInvoiceUrl("https://sandbox.asaas.com/i/stub-updated");
            return res;
        }

        @Override
        public SoapCancelChargeResponse cancelPixCharge(String gatewayChargeId) {
            SoapCancelChargeResponse res = new SoapCancelChargeResponse();
            res.setGatewayChargeId(gatewayChargeId);
            res.setStatus("CANCELED");
            res.setCanceled(true);
            return res;
        }

        @Override
        public SoapObserverRegistrationResponse subscribeObserver(String callbackEndpointUrl) {
            SoapObserverRegistrationResponse res = new SoapObserverRegistrationResponse();
            res.setEndpointUrl(callbackEndpointUrl);
            res.setActive(true);
            return res;
        }

        @Override
        public SoapObserverRegistrationResponse unsubscribeObserver(String callbackEndpointUrl) {
            SoapObserverRegistrationResponse res = new SoapObserverRegistrationResponse();
            res.setEndpointUrl(callbackEndpointUrl);
            res.setActive(false);
            return res;
        }

        @Override
        public String ping() {
            return "CHARGE_PROXY_OK";
        }
    }

    @TestConfiguration
    static class TestProxySoapConfig {
        @Bean
        public Endpoint stubProxyEndpoint(Bus bus) {
            EndpointImpl endpoint = new EndpointImpl(bus, new StubChargeProxyEndpoint());
            endpoint.publish("/test-proxy");
            return endpoint;
        }
    }

    private static synchronized int resolvePort() {
        if (fixedPort == 0) {
            try (ServerSocket socket = new ServerSocket(0)) {
                fixedPort = socket.getLocalPort();
            } catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        }
        return fixedPort;
    }

    @DynamicPropertySource
    static void configureProps(DynamicPropertyRegistry registry) {
        int port = resolvePort();
        registry.add("server.port", () -> port);
        registry.add("database.url", () -> "jdbc:h2:mem:dac_manager_db;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        registry.add("database.username", () -> "sa");
        registry.add("database.password", () -> "");
        registry.add("database.driver-class-name", () -> "org.h2.Driver");
        registry.add("proxy.soap-url", () -> "http://127.0.0.1:" + port + "/ws/test-proxy");
        registry.add("proxy.auto-subscribe-on-startup", () -> "false");
        registry.add("notification.mail.enabled", () -> "true");
        registry.add("notification.mail.fail-on-delivery-error", () -> "true");
    }

    @BeforeEach
    void prepareMailMock() {
        when(mailSender.createMimeMessage()).thenAnswer(inv -> new MimeMessage(Session.getInstance(new Properties())));
        doNothing().when(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldRollbackExplicitJdbcTransactionOnFailure() {
        Customer transientCustomer = Customer.createNew("Rollback User", "rollback@example.org", "11144477735");

        assertThatThrownBy(() -> transactionManager.executeInTransaction(() -> {
            customerRepository.save(transientCustomer);
            throw new IllegalStateException("Simulated mid-transaction failure");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(customerRepository.findById(transientCustomer.id())).isEmpty();
    }

    @Test
    void shouldExecuteFullBillingLifecycleAcrossLayersSoapObserverAndEmail() {
        var diagResp = restClient.getForEntity("/api/status", String.class);
        assertThat(diagResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(diagResp.getBody()).contains("\"status\":\"UP\"");

        var customerResp = restClient.postForEntity(
                "/api/customers",
                new CreateCustomerRequest("Carlos Mendes", "carlos@example.org", "00000000191"),
                CustomerResponse.class
        );
        assertThat(customerResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        CustomerResponse customer = customerResp.getBody();
        assertThat(customer).isNotNull();

        var chargeResp = restClient.postForEntity(
                "/api/charges",
                new CreateChargeRequest(customer.id(), new BigDecimal("120.00"), LocalDate.now().plusDays(10), "Curso DAC", true),
                ChargeResponse.class
        );
        assertThat(chargeResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ChargeResponse createdCharge = chargeResp.getBody();
        assertThat(createdCharge).isNotNull();
        assertThat(createdCharge.status()).isEqualTo(ChargeStatus.REGISTERED);
        assertThat(createdCharge.pixCopyPaste()).isEqualTo("000201STUBPIX");

        var updateEntity = new RequestEntity<>(
                new UpdateChargeRequest(new BigDecimal("145.00"), LocalDate.now().plusDays(15), "Curso DAC Atualizado"),
                HttpMethod.PUT,
                URI.create("/api/charges/" + createdCharge.id())
        );
        var updatedResp = restClient.exchange(updateEntity, ChargeResponse.class);
        assertThat(updatedResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedResp.getBody().amount()).isEqualByComparingTo("145.00");
        assertThat(updatedResp.getBody().pixCopyPaste()).isEqualTo("000201UPDATEDPIX");

        JaxWsProxyFactoryBean observerClientFactory = new JaxWsProxyFactoryBean();
        observerClientFactory.setServiceClass(ChargeManagerObserverSoapPort.class);
        observerClientFactory.setAddress("http://127.0.0.1:" + managerPort + "/ws/observer");
        ChargeManagerObserverSoapPort observerPort = (ChargeManagerObserverSoapPort) observerClientFactory.create();

        SoapHookEventMessage paidEvent = new SoapHookEventMessage();
        paidEvent.setEventId("evt_paid_1");
        paidEvent.setGatewayChargeId(createdCharge.gatewayChargeId());
        paidEvent.setExternalChargeId(createdCharge.id().toString());
        paidEvent.setStatus("PAID");
        assertThat(observerPort.onChargeHookEvent(paidEvent)).isTrue();

        var paidCharge = restClient.getForObject("/api/charges/" + createdCharge.id(), ChargeResponse.class);
        assertThat(paidCharge.status()).isEqualTo(ChargeStatus.PAID);

        var secondChargeResp = restClient.postForEntity(
                "/api/charges",
                new CreateChargeRequest(customer.id(), new BigDecimal("60.00"), LocalDate.now().plusDays(5), "Taxa Extra", true),
                ChargeResponse.class
        );
        ChargeResponse secondCharge = secondChargeResp.getBody();
        assertThat(secondCharge).isNotNull();

        var cancelResp = restClient.exchange(
                RequestEntity.delete(URI.create("/api/charges/" + secondCharge.id())).build(),
                ChargeResponse.class
        );
        assertThat(cancelResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancelResp.getBody().status()).isEqualTo(ChargeStatus.CANCELED);

        verify(mailSender, times(4)).send(any(MimeMessage.class));
    }
}
