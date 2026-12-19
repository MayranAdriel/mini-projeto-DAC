package br.edu.ifpb.dac.chargeproxy.business.service;

import br.edu.ifpb.dac.chargeproxy.business.domain.CreatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.domain.PixChargeGatewayResult;
import br.edu.ifpb.dac.chargeproxy.business.domain.UpdatePixChargeCommand;
import br.edu.ifpb.dac.chargeproxy.business.exception.InvalidGatewayRequestException;
import br.edu.ifpb.dac.chargeproxy.business.observer.ChargeHookEventObserver;
import br.edu.ifpb.dac.chargeproxy.business.observer.ChargeHookEventSubject;
import br.edu.ifpb.dac.chargeproxy.business.observer.ObserverClientFactory;
import br.edu.ifpb.dac.chargeproxy.business.port.ChargeGatewayUseCase;
import br.edu.ifpb.dac.chargeproxy.business.port.PaymentGatewayPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ChargeGatewayService implements ChargeGatewayUseCase {

    private final PaymentGatewayPort paymentGatewayPort;
    private final ChargeHookEventSubject hookEventSubject;
    private final ObserverClientFactory observerClientFactory;

    public ChargeGatewayService(
            PaymentGatewayPort paymentGatewayPort,
            ChargeHookEventSubject hookEventSubject,
            ObserverClientFactory observerClientFactory
    ) {
        this.paymentGatewayPort = paymentGatewayPort;
        this.hookEventSubject = hookEventSubject;
        this.observerClientFactory = observerClientFactory;
    }

    @Override
    public PixChargeGatewayResult createPixCharge(CreatePixChargeCommand command) {
        validateCreateCommand(command);
        return paymentGatewayPort.createPixCharge(command);
    }

    @Override
    public PixChargeGatewayResult updatePixCharge(UpdatePixChargeCommand command) {
        validateUpdateCommand(command);
        return paymentGatewayPort.updatePixCharge(command);
    }

    @Override
    public void cancelPixCharge(String gatewayChargeId) {
        if (gatewayChargeId == null || gatewayChargeId.isBlank()) {
            throw new InvalidGatewayRequestException("Gateway charge ID is required for cancellation");
        }
        paymentGatewayPort.cancelPixCharge(gatewayChargeId.trim());
    }

    @Override
    public void subscribeObserver(String callbackEndpointUrl) {
        if (callbackEndpointUrl == null || callbackEndpointUrl.isBlank()) {
            throw new InvalidGatewayRequestException("Callback endpoint URL is required");
        }
        ChargeHookEventObserver observer = observerClientFactory.createObserver(callbackEndpointUrl.trim());
        hookEventSubject.registerObserver(observer);
    }

    @Override
    public void unsubscribeObserver(String callbackEndpointUrl) {
        hookEventSubject.removeObserver(callbackEndpointUrl);
    }

    @Override
    public List<String> listObservers() {
        return hookEventSubject.listObserverEndpoints();
    }

    @Override
    public String ping() {
        return "CHARGE_PROXY_OK";
    }

    private void validateCreateCommand(CreatePixChargeCommand command) {
        if (command == null) {
            throw new InvalidGatewayRequestException("Create PIX charge command is required");
        }
        if (isBlank(command.customerName()) || isBlank(command.customerEmail()) || isBlank(command.customerCpf())) {
            throw new InvalidGatewayRequestException("Customer name, e-mail, and CPF are required");
        }
        if (command.amount() == null || command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidGatewayRequestException("Charge amount must be greater than zero");
        }
        if (command.dueDate() == null) {
            throw new InvalidGatewayRequestException("Charge due date is required");
        }
    }

    private void validateUpdateCommand(UpdatePixChargeCommand command) {
        if (command == null || isBlank(command.gatewayChargeId())) {
            throw new InvalidGatewayRequestException("Gateway charge ID is required for update");
        }
        if (command.amount() == null || command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidGatewayRequestException("Charge amount must be greater than zero");
        }
        if (command.dueDate() == null) {
            throw new InvalidGatewayRequestException("Charge due date is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
