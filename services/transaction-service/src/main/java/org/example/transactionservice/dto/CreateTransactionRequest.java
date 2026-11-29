package org.example.transactionservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
import org.example.transactionservice.entity.TransactionType;

public record CreateTransactionRequest(
        @NotNull UUID userId,
        @NotNull UUID senderWalletId,
        @NotNull UUID receiverWalletId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
        @NotBlank @Size(min = 3, max = 3) @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotNull TransactionType type,
        @Size(max = 512) String description,
        @NotBlank @Size(max = 255) String idempotencyKey) {
}
