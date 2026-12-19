package br.edu.ifpb.dac.chargeproxy.api.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SoapPixChargeResponse", namespace = "http://soap.dac.ifpb.edu.br/proxy")
public class SoapPixChargeResponse {

    private String gatewayChargeId;
    private String status;
    private String pixCopyPaste;
    private String pixQrCodeBase64;
    private String invoiceUrl;

    public SoapPixChargeResponse() {
    }

    public SoapPixChargeResponse(
            String gatewayChargeId,
            String status,
            String pixCopyPaste,
            String pixQrCodeBase64,
            String invoiceUrl
    ) {
        this.gatewayChargeId = gatewayChargeId;
        this.status = status;
        this.pixCopyPaste = pixCopyPaste;
        this.pixQrCodeBase64 = pixQrCodeBase64;
        this.invoiceUrl = invoiceUrl;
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

    public String getPixCopyPaste() {
        return pixCopyPaste;
    }

    public void setPixCopyPaste(String pixCopyPaste) {
        this.pixCopyPaste = pixCopyPaste;
    }

    public String getPixQrCodeBase64() {
        return pixQrCodeBase64;
    }

    public void setPixQrCodeBase64(String pixQrCodeBase64) {
        this.pixQrCodeBase64 = pixQrCodeBase64;
    }

    public String getInvoiceUrl() {
        return invoiceUrl;
    }

    public void setInvoiceUrl(String invoiceUrl) {
        this.invoiceUrl = invoiceUrl;
    }
}
