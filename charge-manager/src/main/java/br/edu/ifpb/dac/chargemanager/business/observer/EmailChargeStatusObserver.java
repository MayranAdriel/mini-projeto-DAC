package br.edu.ifpb.dac.chargemanager.business.observer;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeEmailNotifierPort;
import org.springframework.stereotype.Component;

@Component
public class EmailChargeStatusObserver implements ChargeStatusChangeObserver {

    private final ChargeEmailNotifierPort emailNotifierPort;

    public EmailChargeStatusObserver(ChargeEmailNotifierPort emailNotifierPort) {
        this.emailNotifierPort = emailNotifierPort;
    }

    @Override
    public void onStatusChanged(Customer customer, Charge charge, ChargeStatus previousStatus) {
        emailNotifierPort.sendStatusChangeNotification(customer, charge, previousStatus);
    }
}
