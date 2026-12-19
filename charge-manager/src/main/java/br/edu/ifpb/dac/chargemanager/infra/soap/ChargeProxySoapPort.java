package br.edu.ifpb.dac.chargemanager.infra.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(
        name = "ChargeProxyPort",
        targetNamespace = "http://soap.dac.ifpb.edu.br/proxy"
)
public interface ChargeProxySoapPort {

    @WebMethod(operationName = "createPixCharge")
    @WebResult(name = "pixCharge")
    SoapPixChargeResponse createPixCharge(@WebParam(name = "request") SoapCreatePixChargeRequest request);

    @WebMethod(operationName = "updatePixCharge")
    @WebResult(name = "pixCharge")
    SoapPixChargeResponse updatePixCharge(@WebParam(name = "request") SoapUpdatePixChargeRequest request);

    @WebMethod(operationName = "cancelPixCharge")
    @WebResult(name = "cancellation")
    SoapCancelChargeResponse cancelPixCharge(@WebParam(name = "gatewayChargeId") String gatewayChargeId);

    @WebMethod(operationName = "subscribeObserver")
    @WebResult(name = "subscription")
    SoapObserverRegistrationResponse subscribeObserver(@WebParam(name = "callbackEndpointUrl") String callbackEndpointUrl);

    @WebMethod(operationName = "unsubscribeObserver")
    @WebResult(name = "subscription")
    SoapObserverRegistrationResponse unsubscribeObserver(@WebParam(name = "callbackEndpointUrl") String callbackEndpointUrl);

    @WebMethod(operationName = "ping")
    @WebResult(name = "pong")
    String ping();
}
