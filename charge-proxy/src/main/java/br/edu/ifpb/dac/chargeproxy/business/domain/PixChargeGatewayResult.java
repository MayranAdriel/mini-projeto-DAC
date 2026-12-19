package br.edu.ifpb.dac.chargeproxy.business.domain;

public record PixChargeGatewayResult(
        String gatewayChargeId,
        SystemChargeStatus status,
        String pixCopyPaste,
        String pixQrCodeBase64,
        String invoiceUrl
) {
}
