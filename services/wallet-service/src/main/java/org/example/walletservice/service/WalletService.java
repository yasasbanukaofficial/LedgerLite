package org.example.walletservice.service;

import org.example.walletservice.dto.CreateWalletRequest;
import org.example.walletservice.dto.DeleteWalletRequest;
import org.example.walletservice.dto.UpdateWalletRequest;
import org.example.walletservice.dto.WalletResponse;
import org.example.walletservice.entity.Wallet;
import org.example.walletservice.exceptions.InvalidWalletStatusException;
import org.example.walletservice.exceptions.WalletNotActiveException;
import org.example.walletservice.exceptions.WalletNotFoundException;
import org.example.walletservice.exceptions.WalletNumberAlreadyExistsException;
import org.example.walletservice.repository.WalletRepository;
import org.example.walletservice.util.WalletUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public WalletResponse createWallet(CreateWalletRequest request) {
        BigDecimal balance = request.balance() == null ? BigDecimal.ZERO.setScale(2) : request.balance();
        String currency = WalletUtil.normalizeCurrency(request.currency());
        String walletNumber = generateUniqueWalletNumber();
        Wallet wallet = Wallet.create(request.userId(), walletNumber, currency, balance);

        try {
            return WalletResponse.from(walletRepository.saveAndFlush(wallet));
        } catch (DataIntegrityViolationException exception) {
            throw new WalletNumberAlreadyExistsException(walletNumber);
        }
    }

    public void deleteWallet(DeleteWalletRequest request) {
        walletRepository.delete(findWallet(request.id()));
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID id) {
        return WalletResponse.from(findWallet(id));
    }

    @Transactional(readOnly = true)
    public WalletResponse getWalletByNumber(String walletNumber) {
        Wallet wallet = walletRepository.findByWalletNumber(walletNumber)
                .orElseThrow(() -> new WalletNotFoundException(walletNumber));
        return WalletResponse.from(wallet);
    }

    @Transactional(readOnly = true)
    public List<WalletResponse> getWalletsByUser(UUID userId) {
        return walletRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(WalletResponse::from)
                .toList();
    }

    public WalletResponse updateWallet(UUID id, UpdateWalletRequest request) {
        if (request.balance() == null && request.status() == null) {
            throw new IllegalArgumentException("At least one of balance or status must be provided");
        }

        Wallet wallet = findWallet(id);

        if (request.balance() != null) {
            if (!wallet.allowsTransactions()) {
                throw new WalletNotActiveException(wallet.getWalletNumber(), wallet.getStatus());
            }
            wallet.updateBalance(request.balance());
        }

        if (request.status() != null && request.status() != wallet.getStatus()) {
            if (!wallet.getStatus().canTransitionTo(request.status())) {
                throw new InvalidWalletStatusException(wallet.getStatus(), request.status());
            }
            wallet.changeStatus(request.status());
        }

        return WalletResponse.from(walletRepository.save(wallet));
    }

    private Wallet findWallet(UUID id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new WalletNotFoundException(id));
    }

    private String generateUniqueWalletNumber() {
        String walletNumber;
        do {
            walletNumber = WalletUtil.generateWalletNumber();
        } while (walletRepository.existsByWalletNumber(walletNumber));
        return walletNumber;
    }
}
