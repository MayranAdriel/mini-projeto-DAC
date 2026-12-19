package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChargeRepository {

    Charge save(Charge charge);

    Charge update(Charge charge);

    Optional<Charge> findById(UUID id);

    Optional<Charge> findByGatewayChargeId(String gatewayChargeId);

    List<Charge> findAll(UUID customerId, ChargeStatus status);

    long count();
}
