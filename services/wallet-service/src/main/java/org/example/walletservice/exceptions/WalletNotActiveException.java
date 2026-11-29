package org.example.walletservice.exceptions;

import org.example.walletservice.enums.WalletStatus;

public class WalletNotActiveException extends RuntimeException {

    public WalletNotActiveException(String walletNumber, WalletStatus status) {
        super("Wallet " + walletNumber + " cannot be updated while status is " + status);
    }
}
