package org.example.transactionservice.client;

import java.util.List;
import java.util.UUID;
import org.example.transactionservice.dto.UpdateWalletBalanceRequest;
import org.example.transactionservice.dto.WalletDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "wallet-service")
public interface WalletFeignClient {

    @GetMapping("/wallet/{id}")
    WalletDetailsResponse getWallet(@PathVariable("id") UUID id);

    @GetMapping("/wallet")
    List<WalletDetailsResponse> getWalletsByUser(@RequestParam("userId") UUID userId);

    @PatchMapping("/wallet/{id}")
    WalletDetailsResponse updateBalance(
            @PathVariable("id") UUID id,
            @RequestBody UpdateWalletBalanceRequest request);
}
