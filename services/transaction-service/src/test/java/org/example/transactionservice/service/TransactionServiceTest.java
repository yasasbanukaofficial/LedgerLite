package org.example.transactionservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.example.transactionservice.dto.CreateTransactionRequest;
import org.example.transactionservice.entity.Transaction;
import org.example.transactionservice.entity.TransactionStatus;
import org.example.transactionservice.entity.TransactionType;
import org.example.transactionservice.exception.IdempotencyKeyConflictException;
import org.example.transactionservice.exception.InvalidTransactionException;
import org.example.transactionservice.exception.TransactionNotFoundException;
import org.example.transactionservice.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionService service;

    @Test
    void createsTransactionWithPendingStatusAndGeneratedReference() {
        CreateTransactionRequest request = request("key-1");
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction created = service.create(request);

        assertThat(created.getStatus()).isEqualTo(TransactionStatus.PENDING);
        assertThat(created.getReferenceNumber()).startsWith("TXN-");
        assertThat(created.getAmount()).isEqualByComparingTo(request.amount());
        assertThat(created.getCurrency()).isEqualTo("USD");
    }

    @Test
    void replaysExistingTransactionForSamePayload() {
        CreateTransactionRequest request = request("key-1");
        Transaction existing = transactionFrom(request);
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));

        assertThat(service.create(request)).isSameAs(existing);
        verify(repository, never()).saveAndFlush(any(Transaction.class));
    }

    @Test
    void rejectsSameKeyWithDifferentPayload() {
        CreateTransactionRequest request = request("key-1");
        Transaction existing = transactionFrom(request);
        existing.setAmount(new BigDecimal("99.00"));
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IdempotencyKeyConflictException.class);
        verify(repository, never()).saveAndFlush(any(Transaction.class));
    }

    @Test
    void rejectsSameSenderAndReceiverWallets() {
        UUID walletId = UUID.randomUUID();
        CreateTransactionRequest request = new CreateTransactionRequest(
                walletId, walletId, new BigDecimal("10.00"), "USD",
                TransactionType.TRANSFER, null, "key-1");

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void throwsWhenTransactionDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(TransactionNotFoundException.class);
    }

    private CreateTransactionRequest request(String idempotencyKey) {
        return new CreateTransactionRequest(
                UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("10.00"), "USD",
                TransactionType.TRANSFER, "test transfer", idempotencyKey);
    }

    private Transaction transactionFrom(CreateTransactionRequest request) {
        return Transaction.builder()
                .referenceNumber("TXN-1")
                .senderWalletId(request.senderWalletId())
                .receiverWalletId(request.receiverWalletId())
                .amount(request.amount())
                .currency(request.currency())
                .type(request.type())
                .status(TransactionStatus.PENDING)
                .description(request.description())
                .idempotencyKey(request.idempotencyKey())
                .build();
    }
}
