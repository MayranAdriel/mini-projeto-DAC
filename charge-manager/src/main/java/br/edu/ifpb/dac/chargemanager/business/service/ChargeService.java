package br.edu.ifpb.dac.chargemanager.business.service;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.domain.RegisteredPixDetails;
import br.edu.ifpb.dac.chargemanager.business.exception.BusinessRuleException;
import br.edu.ifpb.dac.chargemanager.business.exception.ResourceNotFoundException;
import br.edu.ifpb.dac.chargemanager.business.observer.ChargeStatusChangeObserver;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeProxyGatewayPort;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeRepository;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeUseCase;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ChargeService implements ChargeUseCase {

    private final ChargeRepository chargeRepository;
    private final CustomerRepository customerRepository;
    private final TransactionManager transactionManager;
    private final ChargeProxyGatewayPort chargeProxyGatewayPort;
    private final List<ChargeStatusChangeObserver> statusObservers;

    public ChargeService(
            ChargeRepository chargeRepository,
            CustomerRepository customerRepository,
            TransactionManager transactionManager,
            ChargeProxyGatewayPort chargeProxyGatewayPort,
            List<ChargeStatusChangeObserver> statusObservers
    ) {
        this.chargeRepository = chargeRepository;
        this.customerRepository = customerRepository;
        this.transactionManager = transactionManager;
        this.chargeProxyGatewayPort = chargeProxyGatewayPort;
        this.statusObservers = statusObservers;
    }

    @Override
    public Charge createCharge(
            UUID customerId,
            BigDecimal amount,
            LocalDate dueDate,
            String description,
            boolean registerInGateway
    ) {
        Charge pendingCandidate = Charge.createPending(customerId, amount, dueDate, description);

        Customer customer = transactionManager.executeInTransaction(() -> {
            Customer foundCustomer = findCustomerOrThrow(customerId);
            chargeRepository.save(pendingCandidate);
            return foundCustomer;
        });

        if (!registerInGateway) {
            notifyStatusChanged(customer, pendingCandidate, null);
            return pendingCandidate;
        }

        return registerPendingChargeInGateway(pendingCandidate, customer);
    }

    @Override
    public Charge registerPixInGateway(UUID chargeId) {
        Charge existingCharge = getChargeById(chargeId);
        if (existingCharge.status() != ChargeStatus.PENDING) {
            throw new BusinessRuleException(
                    "Only PENDING charges can be registered in PIX gateway; current status is " + existingCharge.status()
            );
        }
        Customer customer = transactionManager.executeInTransaction(
                () -> findCustomerOrThrow(existingCharge.customerId())
        );
        return registerPendingChargeInGateway(existingCharge, customer);
    }

    @Override
    public Charge updateCharge(
            UUID chargeId,
            BigDecimal amount,
            LocalDate dueDate,
            String description
    ) {
        Charge existingCharge = getChargeById(chargeId);
        if (existingCharge.status().isTerminal()) {
            throw new BusinessRuleException("Cannot alter a charge with status " + existingCharge.status());
        }

        Charge previewCharge = existingCharge.withUpdatedDetails(
                amount,
                dueDate,
                description,
                null,
                null,
                null
        );

        RegisteredPixDetails refreshedPix = null;
        if (existingCharge.gatewayChargeId() != null && !existingCharge.gatewayChargeId().isBlank()) {
            refreshedPix = chargeProxyGatewayPort.updatePixCharge(previewCharge);
        }

        RegisteredPixDetails gatewayDetails = refreshedPix;
        return transactionManager.executeInTransaction(() -> {
            Charge current = findChargeOrThrow(chargeId);
            Charge updated = current.withUpdatedDetails(
                    amount,
                    dueDate,
                    description,
                    gatewayDetails != null ? gatewayDetails.pixCopyPaste() : null,
                    gatewayDetails != null ? gatewayDetails.pixQrCodeBase64() : null,
                    gatewayDetails != null ? gatewayDetails.invoiceUrl() : null
            );
            return chargeRepository.update(updated);
        });
    }

    @Override
    public Charge updateChargeStatus(UUID chargeId, ChargeStatus targetStatus) {
        if (targetStatus == null) {
            throw new BusinessRuleException("Target status is required");
        }
        if (targetStatus == ChargeStatus.CANCELED) {
            return cancelCharge(chargeId);
        }
        if (targetStatus == ChargeStatus.REGISTERED) {
            Charge current = getChargeById(chargeId);
            if (current.status() == ChargeStatus.PENDING && current.gatewayChargeId() == null) {
                return registerPixInGateway(chargeId);
            }
        }

        record TransitionOutcome(Customer customer, Charge updatedCharge, ChargeStatus previousStatus) {
        }

        TransitionOutcome outcome = transactionManager.executeInTransaction(() -> {
            Charge current = findChargeOrThrow(chargeId);
            ChargeStatus previous = current.status();
            Charge transitioned = current.transitionTo(targetStatus);
            Charge saved = previous == transitioned.status() ? current : chargeRepository.update(transitioned);
            Customer customer = findCustomerOrThrow(current.customerId());
            return new TransitionOutcome(customer, saved, previous);
        });

        if (outcome.previousStatus() != outcome.updatedCharge().status()) {
            notifyStatusChanged(outcome.customer(), outcome.updatedCharge(), outcome.previousStatus());
        }

        return outcome.updatedCharge();
    }

    @Override
    public Charge cancelCharge(UUID chargeId) {
        Charge existing = getChargeById(chargeId);
        if (existing.status() == ChargeStatus.CANCELED) {
            throw new BusinessRuleException("Charge is already CANCELED");
        }
        if (!existing.status().canTransitionTo(ChargeStatus.CANCELED)) {
            throw new BusinessRuleException("Cannot cancel a charge in status " + existing.status());
        }

        if (existing.gatewayChargeId() != null && !existing.gatewayChargeId().isBlank()) {
            chargeProxyGatewayPort.cancelPixCharge(existing.gatewayChargeId());
        }

        record CancellationOutcome(Customer customer, Charge canceledCharge, ChargeStatus previousStatus) {
        }

        CancellationOutcome outcome = transactionManager.executeInTransaction(() -> {
            Charge current = findChargeOrThrow(chargeId);
            ChargeStatus previous = current.status();
            Charge canceled = current.transitionTo(ChargeStatus.CANCELED);
            Charge saved = chargeRepository.update(canceled);
            Customer customer = findCustomerOrThrow(current.customerId());
            return new CancellationOutcome(customer, saved, previous);
        });

        notifyStatusChanged(outcome.customer(), outcome.canceledCharge(), outcome.previousStatus());
        return outcome.canceledCharge();
    }

    @Override
    public Charge getChargeById(UUID chargeId) {
        return transactionManager.executeInTransaction(() -> findChargeOrThrow(chargeId));
    }

    @Override
    public List<Charge> listCharges(UUID customerId, ChargeStatus status) {
        return transactionManager.executeInTransaction(() -> chargeRepository.findAll(customerId, status));
    }

    private Charge registerPendingChargeInGateway(Charge pendingCharge, Customer customer) {
        RegisteredPixDetails pixDetails = chargeProxyGatewayPort.registerPixCharge(pendingCharge, customer);

        Charge registeredCharge = transactionManager.executeInTransaction(() -> {
            Charge current = findChargeOrThrow(pendingCharge.id());
            Charge updated = current.markRegistered(
                    pixDetails.gatewayChargeId(),
                    pixDetails.pixCopyPaste(),
                    pixDetails.pixQrCodeBase64(),
                    pixDetails.invoiceUrl()
            );
            return chargeRepository.update(updated);
        });

        notifyStatusChanged(customer, registeredCharge, ChargeStatus.PENDING);
        return registeredCharge;
    }

    private Customer findCustomerOrThrow(UUID customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
    }

    private Charge findChargeOrThrow(UUID chargeId) {
        return chargeRepository.findById(chargeId)
                .orElseThrow(() -> new ResourceNotFoundException("Charge not found: " + chargeId));
    }

    private void notifyStatusChanged(Customer customer, Charge charge, ChargeStatus previousStatus) {
        for (ChargeStatusChangeObserver observer : statusObservers) {
            observer.onStatusChanged(customer, charge, previousStatus);
        }
    }
}
