package br.edu.ifpb.dac.chargemanager.business.service;

import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.exception.DuplicateResourceException;
import br.edu.ifpb.dac.chargemanager.business.exception.ResourceNotFoundException;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerUseCase;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CustomerService implements CustomerUseCase {

    private final CustomerRepository customerRepository;
    private final TransactionManager transactionManager;

    public CustomerService(
            CustomerRepository customerRepository,
            TransactionManager transactionManager
    ) {
        this.customerRepository = customerRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public Customer registerCustomer(String name, String email, String cpf) {
        Customer candidate = Customer.createNew(name, email, cpf);

        return transactionManager.executeInTransaction(() -> {
            customerRepository.findByCpf(candidate.cpf()).ifPresent(existing -> {
                throw new DuplicateResourceException("A customer with the provided CPF already exists");
            });
            customerRepository.findByEmail(candidate.email()).ifPresent(existing -> {
                throw new DuplicateResourceException("A customer with the provided e-mail already exists");
            });
            return customerRepository.save(candidate);
        });
    }

    @Override
    public Customer updateCustomer(UUID id, String name, String email) {
        return transactionManager.executeInTransaction(() -> {
            Customer existing = customerRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));

            Customer updated = existing.withUpdatedContact(name, email);

            customerRepository.findByEmail(updated.email())
                    .filter(found -> !found.id().equals(id))
                    .ifPresent(conflict -> {
                        throw new DuplicateResourceException("Another customer already uses this e-mail");
                    });

            return customerRepository.update(updated);
        });
    }

    @Override
    public Customer getCustomerById(UUID id) {
        return transactionManager.executeInTransaction(() ->
                customerRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id))
        );
    }

    @Override
    public List<Customer> listCustomers() {
        return transactionManager.executeInTransaction(customerRepository::findAll);
    }
}
