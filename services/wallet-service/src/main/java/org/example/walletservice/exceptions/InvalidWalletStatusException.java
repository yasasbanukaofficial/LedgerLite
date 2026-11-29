package org.example.walletservice.exceptions;

import org.example.walletservice.enums.WalletStatus;

public class InvalidWalletStatusException extends RuntimeException {

    public InvalidWalletStatusException(WalletStatus current, WalletStatus target) {
        super("Cannot change wallet status from " + current + " to " + target);
    }
}
