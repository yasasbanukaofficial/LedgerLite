package org.example.transactionservice.util;

import java.util.Locale;
import java.util.UUID;

public final class ReferenceNumberGenerator {

    private ReferenceNumberGenerator() {
    }

    public static String generate() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
    }
}
