package br.edu.ifpb.dac.chargemanager.business.domain;

import br.edu.ifpb.dac.chargemanager.business.exception.BusinessRuleException;

public final class CpfDocument {

    private final String digits;

    private CpfDocument(String digits) {
        this.digits = digits;
    }

    public static CpfDocument of(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("Customer CPF is required");
        }
        String sanitized = rawValue.replaceAll("\\D", "");
        if (sanitized.length() != 11 || hasAllIdenticalDigits(sanitized) || !hasValidCheckDigits(sanitized)) {
            throw new BusinessRuleException("Invalid CPF format or check digits");
        }
        return new CpfDocument(sanitized);
    }

    public String value() {
        return digits;
    }

    private static boolean hasAllIdenticalDigits(String value) {
        char first = value.charAt(0);
        for (int i = 1; i < value.length(); i++) {
            if (value.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasValidCheckDigits(String value) {
        int firstCheck = computeCheckDigit(value, 9, 10);
        int secondCheck = computeCheckDigit(value, 10, 11);
        return Character.getNumericValue(value.charAt(9)) == firstCheck
                && Character.getNumericValue(value.charAt(10)) == secondCheck;
    }

    private static int computeCheckDigit(String value, int length, int initialWeight) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(value.charAt(i)) * (initialWeight - i);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
