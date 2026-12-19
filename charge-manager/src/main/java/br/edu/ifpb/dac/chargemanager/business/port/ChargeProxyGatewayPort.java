package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.domain.RegisteredPixDetails;

public interface ChargeProxyGatewayPort {

    RegisteredPixDetails registerPixCharge(Charge charge, Customer customer);

    RegisteredPixDetails updatePixCharge(Charge charge);

    void cancelPixCharge(String gatewayChargeId);

    void subscribeObserver(String callbackEndpointUrl);

    boolean isReachable();
}
