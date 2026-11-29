package org.example.walletservice.exceptions;

public class WalletNumberAlreadyExistsException extends RuntimeException {

    public WalletNumberAlreadyExistsException(String walletNumber) {
        super("Wallet number already exists: " + walletNumber);
    }
}
