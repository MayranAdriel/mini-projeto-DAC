package br.edu.ifpb.dac.chargemanager.business.port;

import br.edu.ifpb.dac.chargemanager.business.domain.Customer;

import java.util.List;
import java.util.UUID;

public interface CustomerUseCase {

    Customer registerCustomer(String name, String email, String cpf);

    Customer updateCustomer(UUID id, String name, String email);

    Customer getCustomerById(UUID id);

    List<Customer> listCustomers();
}
