package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.domain.SystemDiagnostics;
import br.edu.ifpb.dac.chargemanager.business.port.DiagnosticsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DiagnosticsController {

    private final DiagnosticsUseCase diagnosticsUseCase;

    public DiagnosticsController(DiagnosticsUseCase diagnosticsUseCase) {
        this.diagnosticsUseCase = diagnosticsUseCase;
    }

    @GetMapping({"/status", "/health"})
    public ResponseEntity<SystemDiagnostics> checkSystemStatus() {
        return ResponseEntity.ok(diagnosticsUseCase.checkDiagnostics());
    }
}
