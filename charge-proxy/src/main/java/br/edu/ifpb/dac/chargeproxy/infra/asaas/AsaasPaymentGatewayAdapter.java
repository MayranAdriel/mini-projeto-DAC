package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import br.edu.ifpb.dac.chargeproxy.business.domain.CreatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.domain.PixChargeGatewayResult;
import br.edu.ifpb.dac.chargeproxy.business.domain.SystemChargeStatus;
import br.edu.ifpb.dac.chargeproxy.business.domain.UpdatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.exception.GatewayIntegrationException;
import br.edu.ifpb.dac.chargeproxy.business.port.PaymentGatewayPort;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AsaasPaymentGatewayAdapter implements PaymentGatewayPort {

    private static final String PIX_BILLING_TYPE = "PIX";

    private final AsaasFeignClient feignClient;
    private final Map<String, String> customerIdCache = new ConcurrentHashMap<>();

    public AsaasPaymentGatewayAdapter(AsaasFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    @Override
    public PixChargeGatewayResult createPixCharge(CreatePixChargeCommand command) {
        String asaasCustomerId = resolveOrRegisterCustomer(command);

        AsaasCreatePaymentRequest paymentRequest = new AsaasCreatePaymentRequest(
                asaasCustomerId,
                PIX_BILLING_TYPE,
                command.amount(),
                command.dueDate().toString(),
                command.description(),
                command.externalChargeId()
        );

        AsaasPaymentResponse paymentResponse = feignClient.registerPayment(paymentRequest);
        if (paymentResponse == null || paymentResponse.id() == null || paymentResponse.id().isBlank()) {
            throw new GatewayIntegrationException("ASAAS gateway returned an empty payment identifier");
        }

        AsaasPixQrCodeResponse qrCodeResponse = feignClient.fetchPixQrCode(paymentResponse.id());

        return new PixChargeGatewayResult(
                paymentResponse.id(),
                SystemChargeStatus.REGISTERED,
                qrCodeResponse != null ? qrCodeResponse.payload() : null,
                qrCodeResponse != null ? qrCodeResponse.encodedImage() : null,
                paymentResponse.invoiceUrl()
        );
    }

    @Override
    public PixChargeGatewayResult updatePixCharge(UpdatePixChargeCommand command) {
        AsaasUpdatePaymentRequest updateRequest = new AsaasUpdatePaymentRequest(
                PIX_BILLING_TYPE,
                command.amount(),
                command.dueDate().toString(),
                command.description()
        );

        AsaasPaymentResponse paymentResponse = feignClient.modifyPayment(command.gatewayChargeId(), updateRequest);
        if (paymentResponse == null || paymentResponse.id() == null) {
            throw new GatewayIntegrationException("ASAAS gateway failed to return updated payment details");
        }

        AsaasPixQrCodeResponse qrCodeResponse = feignClient.fetchPixQrCode(paymentResponse.id());

        return new PixChargeGatewayResult(
                paymentResponse.id(),
                SystemChargeStatus.REGISTERED,
                qrCodeResponse != null ? qrCodeResponse.payload() : null,
                qrCodeResponse != null ? qrCodeResponse.encodedImage() : null,
                paymentResponse.invoiceUrl()
        );
    }

    @Override
    public void cancelPixCharge(String gatewayChargeId) {
        AsaasDeletePaymentResponse deleteResponse = feignClient.removePayment(gatewayChargeId);
        if (deleteResponse != null && !deleteResponse.deleted()) {
            throw new GatewayIntegrationException("ASAAS gateway did not confirm charge cancellation");
        }
    }

    private String resolveOrRegisterCustomer(CreatePixChargeCommand command) {
        String sanitizedTaxId = command.customerCpf().replaceAll("\\D", "");
        String cachedId = customerIdCache.get(sanitizedTaxId);
        if (cachedId != null) {
            return cachedId;
        }

        AsaasCustomerResponse createdCustomer = feignClient.registerCustomer(
                new AsaasCreateCustomerRequest(
                        command.customerName(),
                        command.customerEmail(),
                        sanitizedTaxId
                )
        );

        if (createdCustomer == null || createdCustomer.id() == null || createdCustomer.id().isBlank()) {
            throw new GatewayIntegrationException("ASAAS gateway failed to register customer");
        }

        customerIdCache.put(sanitizedTaxId, createdCustomer.id());
        return createdCustomer.id();
    }
}
