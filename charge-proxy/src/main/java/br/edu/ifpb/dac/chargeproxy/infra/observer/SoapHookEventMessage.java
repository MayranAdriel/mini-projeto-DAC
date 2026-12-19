package br.edu.ifpb.dac.chargeproxy.infra.observer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SoapHookEventMessage", namespace = "http://soap.dac.ifpb.edu.br/observer")
public class SoapHookEventMessage {

    private String eventId;
    private String gatewayChargeId;
    private String externalChargeId;
    private String status;
    private String occurredAt;

    public SoapHookEventMessage() {
    }

    public SoapHookEventMessage(
            String eventId,
            String gatewayChargeId,
            String externalChargeId,
            String status,
            String occurredAt
    ) {
        this.eventId = eventId;
        this.gatewayChargeId = gatewayChargeId;
        this.externalChargeId = externalChargeId;
        this.status = status;
        this.occurredAt = occurredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getGatewayChargeId() {
        return gatewayChargeId;
    }

    public void setGatewayChargeId(String gatewayChargeId) {
        this.gatewayChargeId = gatewayChargeId;
    }

    public String getExternalChargeId() {
        return externalChargeId;
    }

    public void setExternalChargeId(String externalChargeId) {
        this.externalChargeId = externalChargeId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(String occurredAt) {
        this.occurredAt = occurredAt;
    }
}
