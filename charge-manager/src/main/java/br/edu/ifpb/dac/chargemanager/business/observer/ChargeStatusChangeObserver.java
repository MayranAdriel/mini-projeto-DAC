package br.edu.ifpb.dac.chargemanager.business.observer;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;

public interface ChargeStatusChangeObserver {

    void onStatusChanged(Customer customer, Charge charge, ChargeStatus previousStatus);
}
