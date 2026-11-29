package org.example.transactionservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.transactionservice.dto.CreateTransactionRequest;
import org.example.transactionservice.dto.UpdateTransactionRequest;
import org.example.transactionservice.dto.WalletDetailsResponse;
import org.example.transactionservice.entity.Transaction;
import org.example.transactionservice.entity.TransactionStatus;
import org.example.transactionservice.exception.IdempotencyKeyConflictException;
import org.example.transactionservice.exception.InvalidTransactionException;
import org.example.transactionservice.exception.TransactionNotFoundException;
import org.example.transactionservice.exception.WalletServiceException;
import org.example.transactionservice.repository.TransactionRepository;
import org.example.transactionservice.util.ReferenceNumberGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;
    private final WalletServiceClient walletClient;

    public TransactionService(TransactionRepository repository, WalletServiceClient walletClient) {
        this.repository = repository;
        this.walletClient = walletClient;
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

        if (transaction.getStatus() == request.status()) {
            return transaction;
        }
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
        if (request.status() == TransactionStatus.COMPLETED) {
            completeWalletTransfer(transaction);
        }

        transaction.setStatus(request.status());
        transaction.setFailureReason(
                request.status() == TransactionStatus.FAILED ? request.failureReason() : null);
        if (request.status() == TransactionStatus.COMPLETED) {
            transaction.setCompletedAt(LocalDateTime.now());
        }
        return transaction;
    }

    private void completeWalletTransfer(Transaction transaction) {
        boolean debited = false;
        try {
            walletClient.debit(transaction.getSenderWalletId(), transaction.getAmount());
            debited = true;
            walletClient.credit(transaction.getReceiverWalletId(), transaction.getAmount());
        } catch (RuntimeException exception) {
            if (debited) {
                try {
                    walletClient.credit(transaction.getSenderWalletId(), transaction.getAmount());
                } catch (RuntimeException compensationFailure) {
                    exception.addSuppressed(compensationFailure);
                }
            }
            throw new WalletServiceException("Failed to complete transaction " + transaction.getId(), exception);
        }
    }

    private void validateWallets(CreateTransactionRequest request) {
        WalletDetailsResponse sender = walletClient.getWallet(request.senderWalletId());
        WalletDetailsResponse receiver = walletClient.getWallet(request.receiverWalletId());

        if (!request.userId().equals(sender.userId())) {
            throw new InvalidTransactionException("Sender wallet does not belong to the requesting user");
        }
        if (!"ACTIVE".equalsIgnoreCase(sender.status())
                || !"ACTIVE".equalsIgnoreCase(receiver.status())) {
            throw new InvalidTransactionException("Both wallets must be active");
        }
        if (!request.currency().equals(sender.currency())
                || !request.currency().equals(receiver.currency())) {
            throw new InvalidTransactionException("Wallet currencies must match the transaction currency");
        }
        if (sender.balance().compareTo(request.amount()) < 0) {
            throw new InvalidTransactionException("Sender wallet has insufficient balance");
        }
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
        validateWallets(request);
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
