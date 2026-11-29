package org.example.transactionservice.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;
import org.example.transactionservice.entity.Transaction;
import org.example.transactionservice.entity.TransactionStatus;
import org.example.transactionservice.entity.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository repository;

    @Test
    void persistsTransactionWithGeneratedIdAndTimestamps() {
        Transaction saved = repository.saveAndFlush(transaction("TXN-1", "key-1"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(TransactionStatus.PENDING);
        assertThat(repository.findByReferenceNumber("TXN-1")).contains(saved);
        assertThat(repository.findByIdempotencyKey("key-1")).contains(saved);
    }

    @Test
    void rejectsDuplicateIdempotencyKey() {
        repository.saveAndFlush(transaction("TXN-1", "shared-key"));

        assertThatThrownBy(() -> repository.saveAndFlush(transaction("TXN-2", "shared-key")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Transaction transaction(String referenceNumber, String idempotencyKey) {
        return Transaction.builder()
                .referenceNumber(referenceNumber)
                .senderWalletId(UUID.randomUUID())
                .receiverWalletId(UUID.randomUUID())
                .amount(new BigDecimal("10.00"))
                .currency("USD")
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.PENDING)
                .idempotencyKey(idempotencyKey)
                .build();
    }
}
