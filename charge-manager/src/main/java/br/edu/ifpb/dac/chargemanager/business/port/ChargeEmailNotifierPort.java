package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;

public interface ChargeEmailNotifierPort {

    void sendStatusChangeNotification(Customer customer, Charge charge, ChargeStatus previousStatus);
}
