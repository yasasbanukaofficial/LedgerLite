package org.example.transactionservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletDetailsResponse(
        UUID id,
        UUID userId,
        String walletNumber,
        String currency,
        BigDecimal balance,
        String status) {
}
