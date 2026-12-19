package br.edu.ifpb.dac.chargeproxy.business.port;

import br.edu.ifpb.dac.chargeproxy.business.domain.CreatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.domain.PixChargeGatewayResult;
import br.edu.ifpb.dac.chargeproxy.business.domain.UpdatePixChargeCommand;

public interface PaymentGatewayPort {

    PixChargeGatewayResult createPixCharge(CreatePixChargeCommand command);

    PixChargeGatewayResult updatePixCharge(UpdatePixChargeCommand command);

    void cancelPixCharge(String gatewayChargeId);
}
