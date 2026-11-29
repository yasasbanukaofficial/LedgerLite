package org.example.transactionservice.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.example.transactionservice.dto.CreateTransactionRequest;
import org.example.transactionservice.dto.TransactionResponse;
import org.example.transactionservice.dto.UpdateTransactionRequest;
import org.example.transactionservice.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
        return TransactionResponse.from(transactionService.create(request));
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable UUID id) {
        return TransactionResponse.from(transactionService.getById(id));
    }

    @GetMapping("/reference/{referenceNumber}")
    public TransactionResponse getByReferenceNumber(@PathVariable String referenceNumber) {
        return TransactionResponse.from(transactionService.getByReferenceNumber(referenceNumber));
    }

    @GetMapping
    public List<TransactionResponse> list(
            @RequestParam(required = false) UUID senderWalletId,
            @RequestParam(required = false) UUID receiverWalletId) {
        return transactionService.list(senderWalletId, receiverWalletId).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @PatchMapping("/{id}")
    public TransactionResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        return TransactionResponse.from(transactionService.updateStatus(id, request));
    }
}
