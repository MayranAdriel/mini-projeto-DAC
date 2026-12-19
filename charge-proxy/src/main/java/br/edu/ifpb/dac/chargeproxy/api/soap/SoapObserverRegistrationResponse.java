package br.edu.ifpb.dac.chargeproxy.api.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SoapObserverRegistrationResponse", namespace = "http://soap.dac.ifpb.edu.br/proxy")
public class SoapObserverRegistrationResponse {

    private String endpointUrl;
    private boolean active;

    public SoapObserverRegistrationResponse() {
    }

    public SoapObserverRegistrationResponse(String endpointUrl, boolean active) {
        this.endpointUrl = endpointUrl;
        this.active = active;
    }

    public String getEndpointUrl() {
        return endpointUrl;
    }

    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
