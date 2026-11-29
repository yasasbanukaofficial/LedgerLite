package org.example.transactionservice.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.transactionservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    List<Transaction> findAllByOrderByCreatedAtDesc();

    List<Transaction> findBySenderWalletIdOrderByCreatedAtDesc(UUID senderWalletId);

    List<Transaction> findByReceiverWalletIdOrderByCreatedAtDesc(UUID receiverWalletId);

    List<Transaction> findBySenderWalletIdAndReceiverWalletIdOrderByCreatedAtDesc(
            UUID senderWalletId, UUID receiverWalletId);
}
