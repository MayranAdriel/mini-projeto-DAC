package br.edu.ifpb.dac.chargemanager.business.service;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.observer.ChargeStatusChangeObserver;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeHookObserverUseCase;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeRepository;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChargeHookObserverService implements ChargeHookObserverUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChargeHookObserverService.class);

    private final ChargeRepository chargeRepository;
    private final CustomerRepository customerRepository;
    private final TransactionManager transactionManager;
    private final List<ChargeStatusChangeObserver> statusObservers;

    public ChargeHookObserverService(
            ChargeRepository chargeRepository,
            CustomerRepository customerRepository,
            TransactionManager transactionManager,
            List<ChargeStatusChangeObserver> statusObservers
    ) {
        this.chargeRepository = chargeRepository;
        this.customerRepository = customerRepository;
        this.transactionManager = transactionManager;
        this.statusObservers = statusObservers;
    }

    @Override
    public void handleHookEvent(
            String eventId,
            String gatewayChargeId,
            String externalChargeId,
            ChargeStatus translatedStatus
    ) {
        if (translatedStatus == null) {
            return;
        }

        record HookUpdateOutcome(Customer customer, Charge updatedCharge, ChargeStatus previousStatus, boolean changed) {
        }

        HookUpdateOutcome outcome = transactionManager.executeInTransaction(() -> {
            Optional<Charge> located = locateCharge(gatewayChargeId, externalChargeId);
            if (located.isEmpty()) {
                LOGGER.warn(
                        "Received hook event {} for unknown charge (gatewayId={}, externalId={})",
                        eventId,
                        gatewayChargeId,
                        externalChargeId
                );
                return new HookUpdateOutcome(null, null, null, false);
            }

            Charge current = located.get();
            if (current.status() == translatedStatus) {
                return new HookUpdateOutcome(null, current, current.status(), false);
            }

            if (!current.status().canTransitionTo(translatedStatus)) {
                LOGGER.warn(
                        "Ignoring hook event {} attempting invalid transition {} -> {} for charge {}",
                        eventId,
                        current.status(),
                        translatedStatus,
                        current.id()
                );
                return new HookUpdateOutcome(null, current, current.status(), false);
            }

            ChargeStatus previous = current.status();
            Charge updated = chargeRepository.update(current.transitionTo(translatedStatus));
            Customer customer = customerRepository.findById(updated.customerId()).orElse(null);
            return new HookUpdateOutcome(customer, updated, previous, true);
        });

        if (outcome.changed() && outcome.customer() != null) {
            for (ChargeStatusChangeObserver observer : statusObservers) {
                observer.onStatusChanged(outcome.customer(), outcome.updatedCharge(), outcome.previousStatus());
            }
        }
    }

    private Optional<Charge> locateCharge(String gatewayChargeId, String externalChargeId) {
        if (gatewayChargeId != null && !gatewayChargeId.isBlank()) {
            Optional<Charge> byGatewayId = chargeRepository.findByGatewayChargeId(gatewayChargeId.trim());
            if (byGatewayId.isPresent()) {
                return byGatewayId;
            }
        }
        if (externalChargeId != null && !externalChargeId.isBlank()) {
            try {
                UUID parsedId = UUID.fromString(externalChargeId.trim());
                return chargeRepository.findById(parsedId);
            } catch (IllegalArgumentException ignored) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
}
