package org.example.walletservice.exceptions;

import java.util.UUID;

public class WalletNotFoundException extends RuntimeException {

    public WalletNotFoundException(UUID id) {
        super("Wallet not found: " + id);
    }

    public WalletNotFoundException(String walletNumber) {
        super("Wallet not found: " + walletNumber);
    }
}
