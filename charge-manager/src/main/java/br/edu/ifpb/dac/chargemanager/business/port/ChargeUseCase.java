package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ChargeUseCase {

    Charge createCharge(
            UUID customerId,
            BigDecimal amount,
            LocalDate dueDate,
            String description,
            boolean registerInGateway
    );

    Charge registerPixInGateway(UUID chargeId);

    Charge updateCharge(
            UUID chargeId,
            BigDecimal amount,
            LocalDate dueDate,
            String description
    );

    Charge updateChargeStatus(UUID chargeId, ChargeStatus targetStatus);

    Charge cancelCharge(UUID chargeId);

    Charge getChargeById(UUID chargeId);

    List<Charge> listCharges(UUID customerId, ChargeStatus status);
}
