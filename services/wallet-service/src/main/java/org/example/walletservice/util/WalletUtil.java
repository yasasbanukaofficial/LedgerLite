package org.example.walletservice.util;

import java.util.Locale;
import java.util.UUID;

public final class WalletUtil {

    private static final String WALLET_NUMBER_PREFIX = "WLT-";

    private WalletUtil() {
    }

    public static String normalizeCurrency(String currency) {
        return currency.trim().toUpperCase(Locale.ROOT);
    }

    public static String generateWalletNumber() {
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        return WALLET_NUMBER_PREFIX + randomPart.toUpperCase(Locale.ROOT);
    }
}
