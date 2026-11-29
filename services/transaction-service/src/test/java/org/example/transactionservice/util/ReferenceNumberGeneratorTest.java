package org.example.transactionservice.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReferenceNumberGeneratorTest {

    @Test
    void generatesDistinctTransactionReferences() {
        String first = ReferenceNumberGenerator.generate();
        String second = ReferenceNumberGenerator.generate();

        assertThat(first).startsWith("TXN-");
        assertThat(second).startsWith("TXN-");
        assertThat(first).isNotEqualTo(second);
    }
}
