package org.example.transactionservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.transactionservice.entity.TransactionStatus;

public record UpdateTransactionRequest(
        @NotNull TransactionStatus status,
        @Size(max = 512) String failureReason) {
}
