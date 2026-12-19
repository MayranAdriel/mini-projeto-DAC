package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.SystemDiagnostics;

public interface DiagnosticsUseCase {

    SystemDiagnostics checkDiagnostics();
}
