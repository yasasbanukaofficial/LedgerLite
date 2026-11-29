package org.example.walletservice.enums;

public enum WalletStatus {
    ACTIVE,
    FROZEN,
    CLOSED;

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean allowsTransactions() {
        return isActive();
    }

    public boolean canTransitionTo(WalletStatus target) {
        if (target == null) {
            return false;
        }
        if (this == target) {
            return true;
        }
        return switch (this) {
            case ACTIVE -> target == FROZEN || target == CLOSED;
            case FROZEN -> target == ACTIVE || target == CLOSED;
            case CLOSED -> false;
        };
    }
}
