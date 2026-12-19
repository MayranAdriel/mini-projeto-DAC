package br.edu.ifpb.dac.chargemanager.api.soap;

import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.exception.BusinessRuleException;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeHookObserverUseCase;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@WebService(
        serviceName = "ChargeManagerObserverService",
        portName = "ChargeManagerObserverPort",
        targetNamespace = "http://soap.dac.ifpb.edu.br/observer",
        endpointInterface = "br.edu.ifpb.dac.chargemanager.api.soap.ChargeManagerObserverSoapPort"
)
public class ChargeManagerObserverSoapEndpoint implements ChargeManagerObserverSoapPort {

    private final ChargeHookObserverUseCase observerUseCase;

    public ChargeManagerObserverSoapEndpoint(ChargeHookObserverUseCase observerUseCase) {
        this.observerUseCase = observerUseCase;
    }

    @Override
    public boolean onChargeHookEvent(SoapHookEventMessage event) {
        if (event == null || event.getStatus() == null || event.getStatus().isBlank()) {
            throw new BusinessRuleException("Hook event message and translated status are required");
        }
        ChargeStatus status = ChargeStatus.valueOf(event.getStatus().trim().toUpperCase(Locale.ROOT));
        observerUseCase.handleHookEvent(
                event.getEventId(),
                event.getGatewayChargeId(),
                event.getExternalChargeId(),
                status
        );
        return true;
    }
}
