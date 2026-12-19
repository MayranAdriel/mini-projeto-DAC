package br.edu.ifpb.dac.chargemanager.api.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(
        name = "ChargeManagerObserverPort",
        targetNamespace = "http://soap.dac.ifpb.edu.br/observer"
)
public interface ChargeManagerObserverSoapPort {

    @WebMethod(operationName = "onChargeHookEvent")
    @WebResult(name = "acknowledged")
    boolean onChargeHookEvent(@WebParam(name = "event") SoapHookEventMessage event);
}
