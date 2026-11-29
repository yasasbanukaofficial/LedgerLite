package org.example.transactionservice.exception;

public class IdempotencyKeyConflictException extends RuntimeException {

    private IdempotencyKeyConflictException(String message) {
        super(message);
    }

    public static IdempotencyKeyConflictException payloadMismatch(String idempotencyKey) {
        return new IdempotencyKeyConflictException(
                "Idempotency key reused with a different payload: " + idempotencyKey);
    }

    public static IdempotencyKeyConflictException duplicateRequest(String idempotencyKey) {
        return new IdempotencyKeyConflictException(
                "Idempotency key is already being processed: " + idempotencyKey);
    }
}
