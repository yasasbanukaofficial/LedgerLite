package org.example.transactionservice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.example.transactionservice.dto.UpdateWalletBalanceRequest;
import org.example.transactionservice.dto.WalletDetailsResponse;
import org.example.transactionservice.exception.WalletNotFoundException;
import org.example.transactionservice.exception.WalletServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class WalletServiceClient {

    private final RestClient restClient;

    public WalletServiceClient(
            @Value("${wallet.service.base-url:http://wallet-service:8080}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public WalletDetailsResponse getWallet(UUID walletId) {
        try {
            WalletDetailsResponse wallet = restClient.get()
                    .uri("/wallet/{id}", walletId)
                    .retrieve()
                    .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                            (request, response) -> {
                                throw new WalletNotFoundException(walletId);
                            })
                    .body(WalletDetailsResponse.class);
            requireBody(wallet, walletId);
            return wallet;
        } catch (RestClientResponseException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.getStatusCode());
        }
    }

    public List<WalletDetailsResponse> getWalletsByUser(UUID userId) {
        try {
            List<WalletDetailsResponse> wallets = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/wallet")
                            .queryParam("userId", userId)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<WalletDetailsResponse>>() {
                    });
            if (wallets == null) {
                throw new WalletServiceException("Empty wallet list response for user " + userId);
            }
            return wallets;
        } catch (RestClientResponseException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.getStatusCode());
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
            WalletDetailsResponse wallet = restClient.patch()
                    .uri("/wallet/{id}", walletId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new UpdateWalletBalanceRequest(balance))
                    .retrieve()
                    .body(WalletDetailsResponse.class);
            requireBody(wallet, walletId);
            return wallet;
        } catch (RestClientResponseException exception) {
            throw new WalletServiceException("Wallet service request failed: " + exception.getStatusCode());
        }
    }

    private void requireBody(WalletDetailsResponse wallet, UUID walletId) {
        if (wallet == null) {
            throw new WalletServiceException("Empty wallet response for " + walletId);
        }
    }
}
