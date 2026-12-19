package br.edu.ifpb.dac.chargemanager.business.domain;

public record RegisteredPixDetails(
        String gatewayChargeId,
        String pixCopyPaste,
        String pixQrCodeBase64,
        String invoiceUrl
) {
}
