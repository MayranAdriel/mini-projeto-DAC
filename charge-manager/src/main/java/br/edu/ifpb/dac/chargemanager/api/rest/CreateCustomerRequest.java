package br.edu.ifpb.dac.chargemanager.api.rest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(
        @NotBlank(message = "Name is required")
        String name,
        @NotBlank(message = "E-mail is required")
        @Email(message = "Invalid e-mail format")
        String email,
        @NotBlank(message = "CPF is required")
        String cpf
) {
}
