package org.example.transactionservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.transactionservice.dto.CreateTransactionRequest;
import org.example.transactionservice.dto.UpdateTransactionRequest;
import org.example.transactionservice.entity.Transaction;
import org.example.transactionservice.entity.TransactionStatus;
import org.example.transactionservice.exception.IdempotencyKeyConflictException;
import org.example.transactionservice.exception.InvalidTransactionException;
import org.example.transactionservice.exception.TransactionNotFoundException;
import org.example.transactionservice.repository.TransactionRepository;
import org.example.transactionservice.util.ReferenceNumberGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction create(CreateTransactionRequest request) {
        if (Objects.equals(request.senderWalletId(), request.receiverWalletId())) {
            throw new InvalidTransactionException("Sender and receiver wallets must be different");
        }

        return repository.findByIdempotencyKey(request.idempotencyKey())
                .map(existing -> replayOrReject(existing, request))
                .orElseGet(() -> insert(request));
    }

    @Transactional(readOnly = true)
    public Transaction getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Transaction getByReferenceNumber(String referenceNumber) {
        return repository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new TransactionNotFoundException(referenceNumber));
    }

    @Transactional(readOnly = true)
    public List<Transaction> list(UUID senderWalletId, UUID receiverWalletId) {
        if (senderWalletId != null && receiverWalletId != null) {
            return repository.findBySenderWalletIdAndReceiverWalletIdOrderByCreatedAtDesc(
                    senderWalletId, receiverWalletId);
        }
        if (senderWalletId != null) {
            return repository.findBySenderWalletIdOrderByCreatedAtDesc(senderWalletId);
        }
        if (receiverWalletId != null) {
            return repository.findByReceiverWalletIdOrderByCreatedAtDesc(receiverWalletId);
        }
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Transaction updateStatus(UUID id, UpdateTransactionRequest request) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only pending transactions can be updated");
        }
        if (request.status() == TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Status must be COMPLETED or FAILED");
        }
        if (request.status() == TransactionStatus.FAILED
                && (request.failureReason() == null || request.failureReason().isBlank())) {
            throw new InvalidTransactionException("failureReason is required when a transaction fails");
        }

        transaction.setStatus(request.status());
        transaction.setFailureReason(
                request.status() == TransactionStatus.FAILED ? request.failureReason() : null);
        if (request.status() == TransactionStatus.COMPLETED) {
            transaction.setCompletedAt(LocalDateTime.now());
        }
        return transaction;
    }

    private Transaction replayOrReject(Transaction existing, CreateTransactionRequest request) {
        if (!matches(existing, request)) {
            throw IdempotencyKeyConflictException.payloadMismatch(request.idempotencyKey());
        }
        return existing;
    }

    private boolean matches(Transaction existing, CreateTransactionRequest request) {
        return existing.getSenderWalletId().equals(request.senderWalletId())
                && existing.getReceiverWalletId().equals(request.receiverWalletId())
                && existing.getAmount().compareTo(request.amount()) == 0
                && existing.getCurrency().equals(request.currency())
                && existing.getType() == request.type()
                && Objects.equals(existing.getDescription(), request.description());
    }

    private Transaction insert(CreateTransactionRequest request) {
        Transaction transaction = Transaction.builder()
                .referenceNumber(ReferenceNumberGenerator.generate())
                .senderWalletId(request.senderWalletId())
                .receiverWalletId(request.receiverWalletId())
                .amount(request.amount())
                .currency(request.currency())
                .type(request.type())
                .status(TransactionStatus.PENDING)
                .description(request.description())
                .idempotencyKey(request.idempotencyKey())
                .build();
        try {
            return repository.saveAndFlush(transaction);
        } catch (DataIntegrityViolationException exception) {
            throw IdempotencyKeyConflictException.duplicateRequest(request.idempotencyKey());
        }
    }
}
