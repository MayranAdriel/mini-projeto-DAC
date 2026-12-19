package br.edu.ifpb.dac.chargemanager.business.service;

import br.edu.ifpb.dac.chargemanager.business.domain.SystemDiagnostics;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeProxyGatewayPort;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeRepository;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import br.edu.ifpb.dac.chargemanager.business.port.DatabaseHealthPort;
import br.edu.ifpb.dac.chargemanager.business.port.DiagnosticsUseCase;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class DiagnosticsService implements DiagnosticsUseCase {

    private final DatabaseHealthPort databaseHealthPort;
    private final ChargeProxyGatewayPort chargeProxyGatewayPort;
    private final CustomerRepository customerRepository;
    private final ChargeRepository chargeRepository;
    private final TransactionManager transactionManager;

    public DiagnosticsService(
            DatabaseHealthPort databaseHealthPort,
            ChargeProxyGatewayPort chargeProxyGatewayPort,
            CustomerRepository customerRepository,
            ChargeRepository chargeRepository,
            TransactionManager transactionManager
    ) {
        this.databaseHealthPort = databaseHealthPort;
        this.chargeProxyGatewayPort = chargeProxyGatewayPort;
        this.customerRepository = customerRepository;
        this.chargeRepository = chargeRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public SystemDiagnostics checkDiagnostics() {
        boolean dbHealthy = databaseHealthPort.isHealthy();
        long customers = 0L;
        long charges = 0L;

        if (dbHealthy) {
            long[] counts = transactionManager.executeInTransaction(() -> new long[]{
                    customerRepository.count(),
                    chargeRepository.count()
            });
            customers = counts[0];
            charges = counts[1];
        }

        boolean proxyHealthy = chargeProxyGatewayPort.isReachable();
        String overallStatus = (dbHealthy && proxyHealthy) ? "UP" : "DEGRADED";

        return new SystemDiagnostics(
                "charge-manager",
                overallStatus,
                dbHealthy,
                proxyHealthy,
                customers,
                charges,
                Instant.now().toString()
        );
    }
}
