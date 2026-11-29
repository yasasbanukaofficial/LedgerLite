package org.example.walletservice.dto;

import jakarta.validation.constraints.DecimalMin;
import org.example.walletservice.enums.WalletStatus;

import java.math.BigDecimal;

public record UpdateWalletRequest(
        @DecimalMin(value = "0.00") BigDecimal balance,
        WalletStatus status
) {
}
