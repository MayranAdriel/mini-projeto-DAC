package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/charges")
public class ChargeController {

    private final ChargeUseCase chargeUseCase;

    public ChargeController(ChargeUseCase chargeUseCase) {
        this.chargeUseCase = chargeUseCase;
    }

    @PostMapping
    public ResponseEntity<ChargeResponse> createCharge(@Valid @RequestBody CreateChargeRequest request) {
        Charge created = chargeUseCase.createCharge(
                request.customerId(),
                request.amount(),
                request.dueDate(),
                request.description(),
                request.shouldRegisterInGateway()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ChargeResponse.fromDomain(created));
    }

    @PostMapping("/{id}/pix")
    public ResponseEntity<ChargeResponse> generatePix(@PathVariable("id") UUID id) {
        Charge registered = chargeUseCase.registerPixInGateway(id);
        return ResponseEntity.ok(ChargeResponse.fromDomain(registered));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChargeResponse> updateCharge(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChargeRequest request
    ) {
        Charge updated = chargeUseCase.updateCharge(
                id,
                request.amount(),
                request.dueDate(),
                request.description()
        );
        return ResponseEntity.ok(ChargeResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ChargeResponse> updateStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChargeStatusRequest request
    ) {
        Charge updated = chargeUseCase.updateChargeStatus(id, request.status());
        return ResponseEntity.ok(ChargeResponse.fromDomain(updated));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ChargeResponse> cancelChargeByPost(@PathVariable("id") UUID id) {
        Charge canceled = chargeUseCase.cancelCharge(id);
        return ResponseEntity.ok(ChargeResponse.fromDomain(canceled));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ChargeResponse> cancelCharge(@PathVariable("id") UUID id) {
        Charge canceled = chargeUseCase.cancelCharge(id);
        return ResponseEntity.ok(ChargeResponse.fromDomain(canceled));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChargeResponse> getById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(ChargeResponse.fromDomain(chargeUseCase.getChargeById(id)));
    }

    @GetMapping
    public ResponseEntity<List<ChargeResponse>> listCharges(
            @RequestParam(value = "customerId", required = false) UUID customerId,
            @RequestParam(value = "status", required = false) ChargeStatus status
    ) {
        List<ChargeResponse> items = chargeUseCase.listCharges(customerId, status)
                .stream()
                .map(ChargeResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(items);
    }
}
