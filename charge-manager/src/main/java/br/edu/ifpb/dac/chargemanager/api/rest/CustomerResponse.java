package br.edu.ifpb.dac.chargemanager.api.rest;

import br.edu.ifpb.dac.chargemanager.business.domain.Customer;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(
        UUID id,
        String name,
        String email,
        String cpf,
        Instant createdAt
) {
    public static CustomerResponse fromDomain(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.name(),
                customer.email(),
                customer.cpf(),
                customer.createdAt()
        );
    }
}
