package br.edu.ifpb.dac.chargemanager.business.domain;

public record SystemDiagnostics(
        String service,
        String status,
        boolean databaseConnected,
        boolean proxyConnected,
        long registeredCustomers,
        long registeredCharges,
        String timestamp
) {
}
