package br.edu.ifpb.dac.chargeproxy.business.port;

import br.edu.ifpb.dac.chargeproxy.business.domain.CreatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.domain.PixChargeGatewayResult;
import br.edu.ifpb.dac.chargeproxy.business.domain.UpdatePixChargeCommand;

import java.util.List;

public interface ChargeGatewayUseCase {

    PixChargeGatewayResult createPixCharge(CreatePixChargeCommand command);

    PixChargeGatewayResult updatePixCharge(UpdatePixChargeCommand command);

    void cancelPixCharge(String gatewayChargeId);

    void subscribeObserver(String callbackEndpointUrl);

    void unsubscribeObserver(String callbackEndpointUrl);

    List<String> listObservers();

    String ping();
}
