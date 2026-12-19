package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.port.CustomerUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
public class ClientRegistryRestController {

    private final CustomerUseCase useCase;

    public ClientRegistryRestController(CustomerUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse enroll(@Valid @RequestBody CreateCustomerRequest payload) {
        return CustomerResponse.fromDomain(
                useCase.registerCustomer(payload.name(), payload.email(), payload.cpf())
        );
    }

    @PutMapping("/{customerId}")
    public CustomerResponse revise(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest payload
    ) {
        return CustomerResponse.fromDomain(
                useCase.updateCustomer(customerId, payload.name(), payload.email())
        );
    }

    @GetMapping("/{customerId}")
    public CustomerResponse fetchOne(@PathVariable UUID customerId) {
        return CustomerResponse.fromDomain(useCase.getCustomerById(customerId));
    }

    @GetMapping
    public List<CustomerResponse> fetchAll() {
        return useCase.listCustomers().stream().map(CustomerResponse::fromDomain).toList();
    }
}
