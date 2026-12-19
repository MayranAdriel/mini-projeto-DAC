package br.edu.ifpb.dac.chargemanager.business.domain;

public enum ChargeStatus {
    PENDING,
    REGISTERED,
    CANCELED,
    PAID;

    public boolean isTerminal() {
        return this == CANCELED || this == PAID;
    }

    public boolean canTransitionTo(ChargeStatus target) {
        if (target == null) {
            return false;
        }
        if (this == target) {
            return true;
        }
        return switch (this) {
            case PENDING -> target == REGISTERED || target == CANCELED || target == PAID;
            case REGISTERED -> target == PAID || target == CANCELED;
            case CANCELED, PAID -> false;
        };
    }
}
