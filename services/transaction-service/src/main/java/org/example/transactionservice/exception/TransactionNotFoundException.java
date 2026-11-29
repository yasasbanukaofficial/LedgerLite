package org.example.transactionservice.exception;

import java.util.UUID;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(UUID id) {
        super("Transaction not found: " + id);
    }

    public TransactionNotFoundException(String referenceNumber) {
        super("Transaction not found: " + referenceNumber);
    }
}
