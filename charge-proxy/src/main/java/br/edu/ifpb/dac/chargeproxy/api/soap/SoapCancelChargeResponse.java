package br.edu.ifpb.dac.chargeproxy.api.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SoapCancelChargeResponse", namespace = "http://soap.dac.ifpb.edu.br/proxy")
public class SoapCancelChargeResponse {

    private String gatewayChargeId;
    private String status;
    private boolean canceled;

    public SoapCancelChargeResponse() {
    }

    public SoapCancelChargeResponse(String gatewayChargeId, String status, boolean canceled) {
        this.gatewayChargeId = gatewayChargeId;
        this.status = status;
        this.canceled = canceled;
    }

    public String getGatewayChargeId() {
        return gatewayChargeId;
    }

    public void setGatewayChargeId(String gatewayChargeId) {
        this.gatewayChargeId = gatewayChargeId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
