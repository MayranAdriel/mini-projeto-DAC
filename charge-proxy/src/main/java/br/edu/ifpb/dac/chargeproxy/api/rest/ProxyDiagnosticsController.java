package br.edu.ifpb.dac.chargeproxy.api.rest;

import br.edu.ifpb.dac.chargeproxy.business.port.ChargeGatewayUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProxyDiagnosticsController {

    private final ChargeGatewayUseCase chargeGatewayUseCase;

    public ProxyDiagnosticsController(ChargeGatewayUseCase chargeGatewayUseCase) {
        this.chargeGatewayUseCase = chargeGatewayUseCase;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkHealth() {
        List<String> observers = chargeGatewayUseCase.listObservers();
        return ResponseEntity.ok(Map.of(
                "service", "charge-proxy",
                "status", "UP",
                "registeredObservers", observers.size(),
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/observers")
    public ResponseEntity<Map<String, Object>> listObservers() {
        return ResponseEntity.ok(Map.of(
                "observers", chargeGatewayUseCase.listObservers()
        ));
    }
}
