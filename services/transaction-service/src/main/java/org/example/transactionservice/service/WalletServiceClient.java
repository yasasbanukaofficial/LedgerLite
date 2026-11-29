package org.example.transactionservice.service;

import feign.FeignException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.example.transactionservice.client.WalletFeignClient;
import org.example.transactionservice.dto.UpdateWalletBalanceRequest;
import org.example.transactionservice.dto.WalletDetailsResponse;
import org.example.transactionservice.exception.WalletNotFoundException;
import org.example.transactionservice.exception.WalletServiceException;
import org.springframework.stereotype.Component;

@Component
public class WalletServiceClient {

    private final WalletFeignClient walletFeignClient;

    public WalletServiceClient(WalletFeignClient walletFeignClient) {
        this.walletFeignClient = walletFeignClient;
    }

    public WalletDetailsResponse getWallet(UUID walletId) {
        try {
            WalletDetailsResponse wallet = walletFeignClient.getWallet(walletId);
            requireBody(wallet, walletId);
            return wallet;
        } catch (FeignException.NotFound exception) {
            throw new WalletNotFoundException(walletId);
        } catch (FeignException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.status());
        }
    }

    public List<WalletDetailsResponse> getWalletsByUser(UUID userId) {
        try {
            List<WalletDetailsResponse> wallets = walletFeignClient.getWalletsByUser(userId);
            if (wallets == null) {
                throw new WalletServiceException("Empty wallet list response for user " + userId);
            }
            return wallets;
        } catch (FeignException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.status());
        }
    }

    public WalletDetailsResponse debit(UUID walletId, BigDecimal amount) {
        WalletDetailsResponse wallet = getWallet(walletId);
        return updateBalance(walletId, wallet.balance().subtract(amount));
    }

    public WalletDetailsResponse credit(UUID walletId, BigDecimal amount) {
        WalletDetailsResponse wallet = getWallet(walletId);
        return updateBalance(walletId, wallet.balance().add(amount));
    }

    private WalletDetailsResponse updateBalance(UUID walletId, BigDecimal balance) {
        try {
            WalletDetailsResponse wallet = walletFeignClient.updateBalance(
                    walletId, new UpdateWalletBalanceRequest(balance));
            requireBody(wallet, walletId);
            return wallet;
        } catch (FeignException.NotFound exception) {
            throw new WalletNotFoundException(walletId);
        } catch (FeignException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.status());
        }
    }

    private void requireBody(WalletDetailsResponse wallet, UUID walletId) {
        if (wallet == null) {
            throw new WalletServiceException("Empty wallet response for " + walletId);
        }
    }
}
