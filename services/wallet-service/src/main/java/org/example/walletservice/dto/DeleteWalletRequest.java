package org.example.walletservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteWalletRequest(@NotNull UUID id) {
}
