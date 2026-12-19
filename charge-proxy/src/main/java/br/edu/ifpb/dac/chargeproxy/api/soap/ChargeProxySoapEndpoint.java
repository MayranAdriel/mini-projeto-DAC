package br.edu.ifpb.dac.chargeproxy.api.soap;

import br.edu.ifpb.dac.chargeproxy.business.domain.CreatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.domain.PixChargeGatewayResult;
import br.edu.ifpb.dac.chargeproxy.business.domain.SystemChargeStatus;
import br.edu.ifpb.dac.chargeproxy.business.domain.UpdatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.exception.InvalidGatewayRequestException;
import br.edu.ifpb.dac.chargeproxy.business.port.ChargeGatewayUseCase;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
@WebService(
        serviceName = "ChargeProxyService",
        portName = "ChargeProxyPort",
        targetNamespace = "http://soap.dac.ifpb.edu.br/proxy",
        endpointInterface = "br.edu.ifpb.dac.chargeproxy.api.soap.ChargeProxySoapPort"
)
public class ChargeProxySoapEndpoint implements ChargeProxySoapPort {

    private final ChargeGatewayUseCase chargeGatewayUseCase;

    public ChargeProxySoapEndpoint(ChargeGatewayUseCase chargeGatewayUseCase) {
        this.chargeGatewayUseCase = chargeGatewayUseCase;
    }

    @Override
    public SoapPixChargeResponse createPixCharge(SoapCreatePixChargeRequest request) {
        if (request == null) {
            throw new InvalidGatewayRequestException("SOAP create PIX charge request is required");
        }
        CreatePixChargeCommand command = new CreatePixChargeCommand(
                request.getExternalChargeId(),
                request.getCustomerName(),
                request.getCustomerEmail(),
                request.getCustomerCpf(),
                request.getAmount(),
                parseDate(request.getDueDate()),
                request.getDescription()
        );
        PixChargeGatewayResult result = chargeGatewayUseCase.createPixCharge(command);
        return toSoapResponse(result);
    }

    @Override
    public SoapPixChargeResponse updatePixCharge(SoapUpdatePixChargeRequest request) {
        if (request == null) {
            throw new InvalidGatewayRequestException("SOAP update PIX charge request is required");
        }
        UpdatePixChargeCommand command = new UpdatePixChargeCommand(
                request.getGatewayChargeId(),
                request.getAmount(),
                parseDate(request.getDueDate()),
                request.getDescription()
        );
        PixChargeGatewayResult result = chargeGatewayUseCase.updatePixCharge(command);
        return toSoapResponse(result);
    }

    @Override
    public SoapCancelChargeResponse cancelPixCharge(String gatewayChargeId) {
        chargeGatewayUseCase.cancelPixCharge(gatewayChargeId);
        return new SoapCancelChargeResponse(gatewayChargeId, SystemChargeStatus.CANCELED.name(), true);
    }

    @Override
    public SoapObserverRegistrationResponse subscribeObserver(String callbackEndpointUrl) {
        chargeGatewayUseCase.subscribeObserver(callbackEndpointUrl);
        return new SoapObserverRegistrationResponse(callbackEndpointUrl, true);
    }

    @Override
    public SoapObserverRegistrationResponse unsubscribeObserver(String callbackEndpointUrl) {
        chargeGatewayUseCase.unsubscribeObserver(callbackEndpointUrl);
        return new SoapObserverRegistrationResponse(callbackEndpointUrl, false);
    }

    @Override
    public String ping() {
        return chargeGatewayUseCase.ping();
    }

    private LocalDate parseDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            throw new InvalidGatewayRequestException("Due date is required in ISO-8601 format (YYYY-MM-DD)");
        }
        try {
            return LocalDate.parse(rawDate.trim());
        } catch (DateTimeParseException exception) {
            throw new InvalidGatewayRequestException("Invalid due date format: " + rawDate);
        }
    }

    private SoapPixChargeResponse toSoapResponse(PixChargeGatewayResult result) {
        return new SoapPixChargeResponse(
                result.gatewayChargeId(),
                result.status().name(),
                result.pixCopyPaste(),
                result.pixQrCodeBase64(),
                result.invoiceUrl()
        );
    }
}
