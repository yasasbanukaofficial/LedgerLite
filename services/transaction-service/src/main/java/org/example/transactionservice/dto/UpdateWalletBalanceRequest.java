package org.example.transactionservice.dto;

import java.math.BigDecimal;

public record UpdateWalletBalanceRequest(BigDecimal balance) {
}
