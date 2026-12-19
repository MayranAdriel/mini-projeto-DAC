package br.edu.ifpb.dac.chargemanager.infra.soap;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.domain.RegisteredPixDetails;
import br.edu.ifpb.dac.chargemanager.business.exception.ExternalServiceException;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeProxyGatewayPort;
import br.edu.ifpb.dac.chargemanager.infra.config.ProxyIntegrationProperties;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.springframework.stereotype.Component;

@Component
public class SoapChargeProxyGatewayAdapter implements ChargeProxyGatewayPort {

    private final ProxyIntegrationProperties properties;
    private volatile ChargeProxySoapPort soapPort;

    public SoapChargeProxyGatewayAdapter(ProxyIntegrationProperties properties) {
        this.properties = properties;
    }

    @Override
    public RegisteredPixDetails registerPixCharge(Charge charge, Customer customer) {
        try {
            SoapCreatePixChargeRequest request = new SoapCreatePixChargeRequest();
            request.setExternalChargeId(charge.id().toString());
            request.setCustomerName(customer.name());
            request.setCustomerEmail(customer.email());
            request.setCustomerCpf(customer.cpf());
            request.setAmount(charge.amount());
            request.setDueDate(charge.dueDate().toString());
            request.setDescription(charge.description());

            SoapPixChargeResponse response = resolvePort().createPixCharge(request);
            return new RegisteredPixDetails(
                    response.getGatewayChargeId(),
                    response.getPixCopyPaste(),
                    response.getPixQrCodeBase64(),
                    response.getInvoiceUrl()
            );
        } catch (Exception exception) {
            throw new ExternalServiceException(
                    "SOAP communication with Charge Proxy failed during PIX registration: " + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public RegisteredPixDetails updatePixCharge(Charge charge) {
        try {
            SoapUpdatePixChargeRequest request = new SoapUpdatePixChargeRequest();
            request.setGatewayChargeId(charge.gatewayChargeId());
            request.setAmount(charge.amount());
            request.setDueDate(charge.dueDate().toString());
            request.setDescription(charge.description());

            SoapPixChargeResponse response = resolvePort().updatePixCharge(request);
            return new RegisteredPixDetails(
                    response.getGatewayChargeId(),
                    response.getPixCopyPaste(),
                    response.getPixQrCodeBase64(),
                    response.getInvoiceUrl()
            );
        } catch (Exception exception) {
            throw new ExternalServiceException(
                    "SOAP communication with Charge Proxy failed during PIX update: " + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public void cancelPixCharge(String gatewayChargeId) {
        try {
            resolvePort().cancelPixCharge(gatewayChargeId);
        } catch (Exception exception) {
            throw new ExternalServiceException(
                    "SOAP communication with Charge Proxy failed during PIX cancellation: " + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public void subscribeObserver(String callbackEndpointUrl) {
        try {
            resolvePort().subscribeObserver(callbackEndpointUrl);
        } catch (Exception exception) {
            throw new ExternalServiceException(
                    "Failed to subscribe observer via SOAP on Charge Proxy: " + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public boolean isReachable() {
        try {
            String reply = resolvePort().ping();
            return "CHARGE_PROXY_OK".equals(reply);
        } catch (Exception exception) {
            return false;
        }
    }

    private ChargeProxySoapPort resolvePort() {
        ChargeProxySoapPort current = this.soapPort;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (this.soapPort == null) {
                JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
                factory.setServiceClass(ChargeProxySoapPort.class);
                factory.setAddress(properties.soapUrl());
                this.soapPort = (ChargeProxySoapPort) factory.create();
            }
            return this.soapPort;
        }
    }
}
