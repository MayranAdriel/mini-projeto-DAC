package br.edu.ifpb.dac.chargemanager.business.domain;

import br.edu.ifpb.dac.chargemanager.business.exception.BusinessRuleException;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public record Customer(
        UUID id,
        String name,
        String email,
        String cpf,
        Instant createdAt
) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static Customer createNew(String name, String email, String rawCpf) {
        String normalizedName = validateName(name);
        String normalizedEmail = validateEmail(email);
        String normalizedCpf = CpfDocument.of(rawCpf).value();
        return new Customer(UUID.randomUUID(), normalizedName, normalizedEmail, normalizedCpf, Instant.now());
    }

    public Customer withUpdatedContact(String updatedName, String updatedEmail) {
        return new Customer(
                this.id,
                validateName(updatedName),
                validateEmail(updatedEmail),
                this.cpf,
                this.createdAt
        );
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Customer name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 150) {
            throw new BusinessRuleException("Customer name must not exceed 150 characters");
        }
        return trimmed;
    }

    private static String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("Customer e-mail is required");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 180 || !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new BusinessRuleException("Customer e-mail format is invalid");
        }
        return normalized;
    }
}
