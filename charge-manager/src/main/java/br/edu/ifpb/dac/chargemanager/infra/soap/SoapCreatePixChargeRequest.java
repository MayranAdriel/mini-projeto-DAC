package br.edu.ifpb.dac.chargemanager.infra.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SoapCreatePixChargeRequest", namespace = "http://soap.dac.ifpb.edu.br/proxy")
public class SoapCreatePixChargeRequest {

    private String externalChargeId;
    private String customerName;
    private String customerEmail;
    private String customerCpf;
    private BigDecimal amount;
    private String dueDate;
    private String description;

    public SoapCreatePixChargeRequest() {
    }

    public String getExternalChargeId() {
        return externalChargeId;
    }

    public void setExternalChargeId(String externalChargeId) {
        this.externalChargeId = externalChargeId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerCpf() {
        return customerCpf;
    }

    public void setCustomerCpf(String customerCpf) {
        this.customerCpf = customerCpf;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
